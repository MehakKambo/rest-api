package com.holidaycache.dto;

import java.time.Instant;
import java.util.List;

/**
 * Snapshot stored in the cache repository for a given country/year key.
 */
public class CachedHolidays {

    private final String countryCode;
    private final int year;
    private final List<Holiday> holidays;
    private final Instant cachedAt;

    public CachedHolidays(String countryCode, int year, List<Holiday> holidays, Instant cachedAt) {
        this.countryCode = countryCode;
        this.year = year;
        this.holidays = holidays;
        this.cachedAt = cachedAt;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public int getYear() {
        return year;
    }

    public List<Holiday> getHolidays() {
        return holidays;
    }

    public Instant getCachedAt() {
        return cachedAt;
    }
}
