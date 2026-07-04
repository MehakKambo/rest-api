package com.holidaycache.controller;

import com.holidaycache.dto.Holiday;
import com.holidaycache.dto.HolidayResponse;
import com.holidaycache.service.HolidayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.Year;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HolidayController.class)
class HolidayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HolidayService holidayService;

    @Test
    void getHolidaysDefaultsToServingFromCache() throws Exception {
        int year = Year.now().getValue();
        when(holidayService.getCurrentYearHolidays(null, false))
                .thenReturn(new HolidayResponse("US", year, true, Instant.now(), List.of(sampleHoliday())));

        mockMvc.perform(get("/api/v1/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.countryCode").value("US"))
                .andExpect(jsonPath("$.fromCache").value(true))
                .andExpect(jsonPath("$.holidays[0].name").value("New Year's Day"));

        verify(holidayService).getCurrentYearHolidays(null, false);
    }

    @Test
    void bypassCacheHeaderForcesFreshCall() throws Exception {
        int year = Year.now().getValue();
        when(holidayService.getCurrentYearHolidays(any(), eq(true)))
                .thenReturn(new HolidayResponse("US", year, false, Instant.now(), List.of(sampleHoliday())));

        mockMvc.perform(get("/api/v1/holidays").header("X-Bypass-Cache", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromCache").value(false));

        verify(holidayService).getCurrentYearHolidays(null, true);
    }

    @Test
    void refreshEndpointInvokesManualRefresh() throws Exception {
        int year = Year.now().getValue();
        when(holidayService.refreshCache(null))
                .thenReturn(new HolidayResponse("US", year, false, Instant.now(), List.of(sampleHoliday())));

        mockMvc.perform(post("/api/v1/holidays/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromCache").value(false));

        verify(holidayService).refreshCache(null);
    }

    private Holiday sampleHoliday() {
        Holiday holiday = new Holiday();
        holiday.setDate(Year.now() + "-01-01");
        holiday.setName("New Year's Day");
        holiday.setLocalName("New Year's Day");
        holiday.setCountryCode("US");
        return holiday;
    }
}
