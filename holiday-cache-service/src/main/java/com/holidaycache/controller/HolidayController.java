package com.holidaycache.controller;

import com.holidaycache.dto.HolidayResponse;
import com.holidaycache.service.HolidayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HolidayController {

    public static final String BYPASS_CACHE_HEADER = "X-Bypass-Cache";

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    /**
     * Returns the current year's public holidays. Reads from the local cache
     * unless the X-Bypass-Cache: true header is supplied, in which case the
     * external public holiday API is called directly and the cache is refreshed.
     */
    @GetMapping("/holidays")
    public ResponseEntity<HolidayResponse> getHolidays(
            @RequestHeader(value = BYPASS_CACHE_HEADER, required = false, defaultValue = "false") boolean bypassCache,
            @RequestParam(value = "countryCode", required = false) String countryCode) {
        return ResponseEntity.ok(holidayService.getCurrentYearHolidays(countryCode, bypassCache));
    }

    /**
     * Manually forces a refresh of the cache for the current year by calling
     * the external public holiday API.
     */
    @PostMapping("/holidays/refresh")
    public ResponseEntity<HolidayResponse> refreshCache(
            @RequestParam(value = "countryCode", required = false) String countryCode) {
        return ResponseEntity.ok(holidayService.refreshCache(countryCode));
    }
}
