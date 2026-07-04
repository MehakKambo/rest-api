package com.holidaycache.service;

import com.holidaycache.dto.HolidayResponse;

public interface HolidayService {

    /**
     * Returns the current year's public holidays for the given (or default) country.
     * Serves from cache unless bypassCache is true, in which case it always calls
     * the external API and refreshes the cache with the result.
     */
    HolidayResponse getCurrentYearHolidays(String countryCode, boolean bypassCache);

    /**
     * Forces a call to the external API for the given (or default) country/current year
     * and overwrites the cache entry.
     */
    HolidayResponse refreshCache(String countryCode);
}
