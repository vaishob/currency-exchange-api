# Currency Exchange API

A Java Spring Boot starter project for a currency exchange API with a clean layered structure. The project is set up to be easy to iterate on as a pet project while still leaving room to grow into a production-ready service.

## Features

- Spring Boot 3.x application using Java 17
- REST controller for exchange-rate lookups
- Service layer for orchestration and business logic
- Dedicated caching layer backed by Caffeine
- External API client built with Spring `RestClient`
- Centralized exception handling
- Basic unit test for service behavior
- GitHub Actions CI workflow
- Lightweight project hygiene for future iterations

## Project Structure

```text
src
|- main
|  |- java/com/example/currencyexchange
|  |  |- cache
|  |  |  |- ExchangeRateCache.java
|  |  |  \- SpringExchangeRateCache.java
|  |  |- client
|  |  |  |- dto/ExternalExchangeRateResponse.java
|  |  |  |- ExchangeRateApiClient.java
|  |  |  \- ExchangeRateClient.java
|  |  |- config
|  |  |  |- CacheConfig.java
|  |  |  |- ExchangeApiProperties.java
|  |  |  \- HttpClientConfig.java
|  |  |- controller
|  |  |  \- CurrencyExchangeController.java
|  |  |- dto
|  |  |  \- ExchangeRateResponse.java
|  |  |- exception
|  |  |  |- ExchangeRateClientException.java
|  |  |  \- GlobalExceptionHandler.java
|  |  |- service
|  |  |  |- CurrencyExchangeService.java
|  |  |  \- DefaultCurrencyExchangeService.java
|  |  \- CurrencyExchangeApiApplication.java
|  \- resources
|     \- application.yml
|- test
|  \- java/com/example/currencyexchange/service
|     \- DefaultCurrencyExchangeServiceTest.java
\- docs
   |- ROADMAP.md
   \- CHANGELOG.md
```

## Architecture Overview

### Controller layer
`CurrencyExchangeController` exposes the REST API:

- `GET /api/v1/exchange-rates?base=USD&target=EUR`

It validates request parameters and delegates to the service layer.

### Service layer
`DefaultCurrencyExchangeService` is responsible for:

- normalizing incoming currency codes
- checking the cache first
- fetching from the external API when the cache misses
- returning a consistent DTO response

### Caching layer
The cache layer is abstracted behind `ExchangeRateCache` so it can later be swapped for Redis or another distributed cache without changing service logic.

Current implementation:

- `SpringExchangeRateCache`
- Caffeine-backed in-memory cache
- 10-minute TTL
- max size of 1000 entries

### External API client
`ExchangeRateApiClient` calls a third-party exchange-rate provider via Spring `RestClient`.

Current behavior:

- calls the `/latest` endpoint
- sends `base` and `symbols` query parameters
- optionally sends an API key header
- validates the response before returning it to the service layer

## API Example

### Request

```http
GET /api/v1/exchange-rates?base=USD&target=EUR
```

### Example JSON response

```json
{
  "baseCurrency": "USD",
  "targetCurrency": "EUR",
  "rate": 0.92,
  "fetchedAt": "2026-03-09T00:00:00Z",
  "cached": false
}
```

## Configuration

Application settings live in `src/main/resources/application.yml`.

```yaml
exchange:
  api:
    base-url: https://api.exchangeratesapi.io/v1
    api-key: ${EXCHANGE_API_KEY:}
```

### Environment variables

- `EXCHANGE_API_KEY`: optional API key for the configured exchange-rate provider

## Running Locally

### Prerequisites

- Java 17
- Maven 3.9+

### Start the application

```bash
mvn spring-boot:run
```

The API will start on `http://localhost:8080`.

### Run tests

```bash
mvn test
```

## Iteration Workflow

This repository is now set up like a long-running pet project rather than a one-off scaffold.

Useful project files:

- `docs/ROADMAP.md` for next milestones
- `docs/CHANGELOG.md` for notable project evolution
- `.github/ISSUE_TEMPLATE/feature_request.md` for new ideas
- `.github/ISSUE_TEMPLATE/bug_report.md` for regressions and breakages
- `.github/pull_request_template.md` for cleaner PRs, even if you are mostly working solo

Suggested habit:

1. Capture ideas in the roadmap or an issue.
2. Ship small focused changes on top of `main` or short-lived branches.
3. Update the changelog when a change materially improves the app.
4. Let GitHub Actions catch accidental regressions.

## GitHub Actions

The repository includes a CI workflow at `.github/workflows/ci.yml` that:

- checks out the code
- sets up Java 17
- runs `mvn test`

## Next Ideas

Some solid next steps for this pet project:

- replace the placeholder provider URL with the exact provider you want to use
- add integration tests for the external API client
- add request logging and metrics
- add retry and timeout policies for outbound calls
- add Redis as an optional cache backend
- add OpenAPI or Swagger documentation
- support currency conversion amounts in addition to raw rates
- track historical exchange rates
- add a simple frontend or dashboard

## Notes

- The external provider endpoint in this starter is configurable.
- Some providers use different authentication headers or response shapes, so you may need to adapt `ExchangeRateApiClient` and `ExternalExchangeRateResponse`.
- Maven was not available in this environment, so I could not run local verification here. The CI workflow is in place to validate pushes on GitHub.

## License

This project is provided as a starter template. Add a license that matches your intended usage before wider sharing.
