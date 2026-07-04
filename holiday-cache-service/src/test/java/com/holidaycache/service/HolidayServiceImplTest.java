package com.holidaycache.service;

import com.holidaycache.client.HolidayApiClient;
import com.holidaycache.dto.CachedHolidays;
import com.holidaycache.dto.Holiday;
import com.holidaycache.dto.HolidayResponse;
import com.holidaycache.repository.HolidayCacheRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HolidayServiceImplTest {

    private final HolidayApiClient apiClient = mock(HolidayApiClient.class);
    private final HolidayCacheRepository cacheRepository = mock(HolidayCacheRepository.class);
    private final HolidayServiceImpl service = new HolidayServiceImpl(apiClient, cacheRepository, "US");

    private final int currentYear = Year.now().getValue();

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.reset(apiClient, cacheRepository);
    }

    @Test
    void returnsCachedDataWhenPresentAndBypassIsFalse() {
        CachedHolidays cached = new CachedHolidays("US", currentYear, List.of(sampleHoliday()), Instant.now());
        when(cacheRepository.find("US", currentYear)).thenReturn(Optional.of(cached));

        HolidayResponse response = service.getCurrentYearHolidays(null, false);

        assertThat(response.isFromCache()).isTrue();
        assertThat(response.getCountryCode()).isEqualTo("US");
        assertThat(response.getHolidays()).hasSize(1);
        verify(apiClient, never()).fetchPublicHolidays(anyInt(), any());
    }

    @Test
    void callsExternalApiAndCachesResultOnCacheMiss() {
        when(cacheRepository.find("US", currentYear)).thenReturn(Optional.empty());
        when(apiClient.fetchPublicHolidays(currentYear, "US")).thenReturn(List.of(sampleHoliday()));

        HolidayResponse response = service.getCurrentYearHolidays(null, false);

        assertThat(response.isFromCache()).isFalse();
        verify(apiClient, times(1)).fetchPublicHolidays(currentYear, "US");

        ArgumentCaptor<CachedHolidays> captor = ArgumentCaptor.forClass(CachedHolidays.class);
        verify(cacheRepository).save(captor.capture());
        assertThat(captor.getValue().getCountryCode()).isEqualTo("US");
        assertThat(captor.getValue().getYear()).isEqualTo(currentYear);
    }

    @Test
    void bypassCacheAlwaysCallsExternalApiEvenWhenCachePresent() {
        CachedHolidays cached = new CachedHolidays("US", currentYear, List.of(sampleHoliday()), Instant.now());
        when(cacheRepository.find("US", currentYear)).thenReturn(Optional.of(cached));
        when(apiClient.fetchPublicHolidays(currentYear, "US")).thenReturn(List.of(sampleHoliday()));

        HolidayResponse response = service.getCurrentYearHolidays(null, true);

        assertThat(response.isFromCache()).isFalse();
        verify(apiClient, times(1)).fetchPublicHolidays(currentYear, "US");
        verify(cacheRepository, times(1)).save(any());
    }

    @Test
    void refreshCacheForcesExternalCallAndOverwritesCache() {
        when(apiClient.fetchPublicHolidays(currentYear, "CA")).thenReturn(List.of(sampleHoliday()));

        HolidayResponse response = service.refreshCache("CA");

        assertThat(response.getCountryCode()).isEqualTo("CA");
        assertThat(response.isFromCache()).isFalse();
        verify(cacheRepository).save(argThatMatchesCountry("CA"));
    }

    @Test
    void blankCountryCodeFallsBackToDefault() {
        when(cacheRepository.find("US", currentYear)).thenReturn(Optional.empty());
        when(apiClient.fetchPublicHolidays(eq(currentYear), eq("US"))).thenReturn(List.of(sampleHoliday()));

        HolidayResponse response = service.getCurrentYearHolidays("   ", false);

        assertThat(response.getCountryCode()).isEqualTo("US");
    }

    private CachedHolidays argThatMatchesCountry(String countryCode) {
        return org.mockito.ArgumentMatchers.argThat(c -> c.getCountryCode().equals(countryCode));
    }

    private Holiday sampleHoliday() {
        Holiday holiday = new Holiday();
        holiday.setDate(currentYear + "-01-01");
        holiday.setName("New Year's Day");
        holiday.setLocalName("New Year's Day");
        holiday.setCountryCode("US");
        return holiday;
    }
}
