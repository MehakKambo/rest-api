package com.holidaycache.repository;

import com.holidaycache.dto.CachedHolidays;
import org.springframework.stereotype.Repository;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple thread-safe, process-local cache store keyed by "COUNTRYCODE-YEAR".
 * No external cache store (Redis, etc.) is required for this service.
 */
@Repository
public class InMemoryHolidayCacheRepository implements HolidayCacheRepository {

    private final Map<String, CachedHolidays> store = new ConcurrentHashMap<>();

    @Override
    public Optional<CachedHolidays> find(String countryCode, int year) {
        return Optional.ofNullable(store.get(key(countryCode, year)));
    }

    @Override
    public void save(CachedHolidays cachedHolidays) {
        store.put(key(cachedHolidays.getCountryCode(), cachedHolidays.getYear()), cachedHolidays);
    }

    @Override
    public void evict(String countryCode, int year) {
        store.remove(key(countryCode, year));
    }

    @Override
    public void clear() {
        store.clear();
    }

    private String key(String countryCode, int year) {
        return countryCode.toUpperCase(Locale.ROOT) + "-" + year;
    }
}
