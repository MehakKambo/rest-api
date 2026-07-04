# Holiday Cache Service

A small Spring Boot microservice that fetches public holiday data from a
third-party API ([Nager.Date](https://date.nager.at)), caches it locally in
memory, and exposes it through a REST API. It follows a standard
**Controller -> Service -> Repository** layering, with a separate client
component for the outbound call to the external API.

This module lives alongside the existing `spring-boot-rest-example` service
in this repository as an independent Maven project (its own `pom.xml`) — it
does not modify or depend on the existing hotel service.

## Architecture

```
controller/   HolidayController        - REST endpoints
service/      HolidayService(+Impl)     - business logic, cache/bypass decision
repository/   HolidayCacheRepository    - in-memory cache store (ConcurrentHashMap)
client/       HolidayApiClient          - calls the external Nager.Date API
dto/          Holiday, CachedHolidays, HolidayResponse
exception/    ExternalApiException + @RestControllerAdvice handler
config/       RestTemplateConfig
```

## Endpoints

### `GET /api/v1/holidays`

Returns the current year's public holidays for a country (default `US`,
configurable via `holiday.cache.default-country-code`).

- By default, serves from the local cache if a cached entry exists for the
  current year; otherwise it calls the external API once and populates the
  cache.
- Pass the header `X-Bypass-Cache: true` to always call the external API
  directly, bypassing the cache read. The result is still written back to the
  cache so subsequent uncached calls stay fresh.
- Optional query param `countryCode` (e.g. `?countryCode=CA`) to look up a
  different country's holidays; each country/year pair is cached separately.

```
GET /api/v1/holidays
GET /api/v1/holidays?countryCode=CA
GET /api/v1/holidays
X-Bypass-Cache: true
```

Response:

```json
{
  "countryCode": "US",
  "year": 2026,
  "fromCache": true,
  "cachedAt": "2026-07-04T12:00:00Z",
  "holidays": [
    { "date": "2026-01-01", "localName": "New Year's Day", "name": "New Year's Day", "countryCode": "US", "fixed": false, "global": true, "types": ["Public"] }
  ]
}
```

### `POST /api/v1/holidays/refresh`

Manually forces a fresh call to the external API for the current year and
overwrites the cache entry. Optional query param `countryCode` (default `US`).

```
POST /api/v1/holidays/refresh
POST /api/v1/holidays/refresh?countryCode=CA
```

## Running locally

```
cd holiday-cache-service
mvn spring-boot:run
```

The service starts on port `8082` (see `src/main/resources/application.yml`).

## Configuration

| Property                          | Default                          | Description                          |
|-----------------------------------|-----------------------------------|---------------------------------------|
| `holiday.api.base-url`            | `https://date.nager.at/api/v3`   | Base URL of the external holidays API |
| `holiday.cache.default-country-code` | `US`                          | Country code used when none supplied  |
| `server.port`                     | `8082`                            | HTTP port                             |

## Tests

```
mvn test
```

Includes unit tests for the service layer (cache hit / miss / bypass /
refresh behavior) and MockMvc tests for the controller.
