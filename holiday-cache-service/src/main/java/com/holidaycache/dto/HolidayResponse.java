package com.holidaycache.dto;

import java.time.Instant;
import java.util.List;

/**
 * API response wrapper: exposes whether the data was served from cache so
 * callers can observe cache behavior.
 */
public class HolidayResponse {

    private final String countryCode;
    private final int year;
    private final boolean fromCache;
    private final Instant cachedAt;
    private final List<Holiday> holidays;

    public HolidayResponse(String countryCode, int year, boolean fromCache, Instant cachedAt, List<Holiday> holidays) {
        this.countryCode = countryCode;
        this.year = year;
        this.fromCache = fromCache;
        this.cachedAt = cachedAt;
        this.holidays = holidays;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public int getYear() {
        return year;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    public Instant getCachedAt() {
        return cachedAt;
    }

    public List<Holiday> getHolidays() {
        return holidays;
    }
}
