# Currency Exchange API

A Java Spring Boot starter project for a currency exchange API with a clean layered structure. The project is designed to be easy to extend into a production-ready service that fetches live rates from an external provider, caches responses, and exposes a simple REST endpoint.

## Features

- Spring Boot 3.x application using Java 17
- REST controller for exchange-rate lookups
- Service layer for orchestration and business logic
- Dedicated caching layer backed by Caffeine
- External API client built with Spring `RestClient`
- Centralized exception handling
- Basic unit test for service behavior
- GitHub Actions CI workflow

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
\- test
   \- java/com/example/currencyexchange/service
      \- DefaultCurrencyExchangeServiceTest.java
```

## Architecture Overview

### 1. Controller layer
`CurrencyExchangeController` exposes the REST API:

- `GET /api/v1/exchange-rates?base=USD&target=EUR`

It validates request parameters and delegates work to the service layer.

### 2. Service layer
`DefaultCurrencyExchangeService` is responsible for:

- normalizing incoming currency codes
- checking the cache first
- fetching from the external API when the cache misses
- returning a consistent DTO response

### 3. Caching layer
The cache layer is abstracted behind `ExchangeRateCache` so it can later be swapped for Redis or another distributed cache without changing service logic.

Current implementation:

- `SpringExchangeRateCache`
- Caffeine-backed in-memory cache
- 10-minute TTL
- max size of 1000 entries

### 4. External API client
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

The API will start on:

```text
http://localhost:8080
```

### Run tests

```bash
mvn test
```

## GitHub Actions

The repository includes a CI workflow at `.github/workflows/ci.yml` that:

- checks out the code
- sets up Java 17
- runs `mvn test`

## Extending This Project

Good next steps for production hardening:

- replace the placeholder provider URL with the exact provider you want to use
- add integration tests for the external API client
- add request logging and metrics
- add retry and timeout policies for outbound calls
- move the cache to Redis for multi-instance deployments
- add OpenAPI or Swagger documentation
- support currency conversion amounts in addition to raw rates

## Create a GitHub Repository

If you want to publish this project to GitHub from your machine, use:

```bash
git init
git add .
git commit -m "Initial commit: currency exchange API"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

If the repository already exists locally, skip `git init` and just add the remote if needed.

## Notes

- The external provider endpoint in this starter is configurable.
- Some providers use different authentication headers or response shapes, so you may need to adapt `ExchangeRateApiClient` and `ExternalExchangeRateResponse`.
- This environment did not have Maven installed for local verification, so CI is included to validate builds once pushed to GitHub.

## License

This project is provided as a starter template. Add a license that matches your intended usage before sharing publicly.
