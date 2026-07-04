package com.holidaycache.client;

import com.holidaycache.dto.Holiday;
import com.holidaycache.exception.ExternalApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Talks to the Nager.Date public holidays API (https://date.nager.at).
 * No API key is required.
 */
@Component
public class HolidayApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public HolidayApiClient(RestTemplate restTemplate,
                             @Value("${holiday.api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<Holiday> fetchPublicHolidays(int year, String countryCode) {
        String url = baseUrl + "/PublicHolidays/{year}/{countryCode}";
        try {
            Holiday[] holidays = restTemplate.getForObject(url, Holiday[].class, year, countryCode);
            return holidays == null ? Collections.emptyList() : Arrays.asList(holidays);
        } catch (RestClientException ex) {
            throw new ExternalApiException(
                    "Failed to fetch public holidays for " + countryCode + "/" + year, ex);
        }
    }
}
