package com.example.currencyexchange.client;

import com.example.currencyexchange.client.dto.ExternalExchangeRateResponse;
import com.example.currencyexchange.config.ExchangeApiProperties;
import com.example.currencyexchange.exception.ExchangeRateClientException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ExchangeRateApiClient implements ExchangeRateClient {

    private final RestClient restClient;
    private final ExchangeApiProperties properties;

    public ExchangeRateApiClient(RestClient exchangeRateRestClient, ExchangeApiProperties properties) {
        this.restClient = exchangeRateRestClient;
        this.properties = properties;
    }

    @Override
    public ExternalExchangeRateResponse getLatestRate(String baseCurrency, String targetCurrency) {
        try {
            ExternalExchangeRateResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/latest")
                            .queryParam("base", baseCurrency)
                            .queryParam("symbols", targetCurrency)
                            .build())
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .header("apikey", properties.apiKey() == null ? "" : properties.apiKey())
                    .retrieve()
                    .body(ExternalExchangeRateResponse.class);

            if (response == null || response.rates() == null || !response.rates().containsKey(targetCurrency)) {
                throw new ExchangeRateClientException("External provider returned an incomplete exchange rate response.");
            }

            return response;
        } catch (RestClientException exception) {
            throw new ExchangeRateClientException("Failed to fetch exchange rate from external provider.", exception);
        }
    }
}
