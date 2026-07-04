package com.holidaycache.service;

import com.holidaycache.client.HolidayApiClient;
import com.holidaycache.dto.CachedHolidays;
import com.holidaycache.dto.Holiday;
import com.holidaycache.dto.HolidayResponse;
import com.holidaycache.repository.HolidayCacheRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Year;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class HolidayServiceImpl implements HolidayService {

    private final HolidayApiClient apiClient;
    private final HolidayCacheRepository cacheRepository;
    private final String defaultCountryCode;

    public HolidayServiceImpl(HolidayApiClient apiClient,
                               HolidayCacheRepository cacheRepository,
                               @Value("${holiday.cache.default-country-code}") String defaultCountryCode) {
        this.apiClient = apiClient;
        this.cacheRepository = cacheRepository;
        this.defaultCountryCode = defaultCountryCode;
    }

    @Override
    public HolidayResponse getCurrentYearHolidays(String countryCode, boolean bypassCache) {
        String resolvedCountryCode = resolveCountryCode(countryCode);
        int year = currentYear();

        if (!bypassCache) {
            Optional<CachedHolidays> cached = cacheRepository.find(resolvedCountryCode, year);
            if (cached.isPresent()) {
                return toResponse(cached.get(), true);
            }
        }

        return fetchAndCache(resolvedCountryCode, year);
    }

    @Override
    public HolidayResponse refreshCache(String countryCode) {
        return fetchAndCache(resolveCountryCode(countryCode), currentYear());
    }

    private HolidayResponse fetchAndCache(String countryCode, int year) {
        List<Holiday> holidays = apiClient.fetchPublicHolidays(year, countryCode);
        CachedHolidays cachedHolidays = new CachedHolidays(countryCode, year, holidays, Instant.now());
        cacheRepository.save(cachedHolidays);
        return toResponse(cachedHolidays, false);
    }

    private String resolveCountryCode(String countryCode) {
        return StringUtils.hasText(countryCode) ? countryCode.trim() : defaultCountryCode;
    }

    private int currentYear() {
        return Year.now().getValue();
    }

    private HolidayResponse toResponse(CachedHolidays cachedHolidays, boolean fromCache) {
        return new HolidayResponse(
                cachedHolidays.getCountryCode(),
                cachedHolidays.getYear(),
                fromCache,
                cachedHolidays.getCachedAt(),
                cachedHolidays.getHolidays());
    }
}
