package com.holidaycache.repository;

import com.holidaycache.dto.CachedHolidays;

import java.util.Optional;

public interface HolidayCacheRepository {

    Optional<CachedHolidays> find(String countryCode, int year);

    void save(CachedHolidays cachedHolidays);

    void evict(String countryCode, int year);

    void clear();
}
