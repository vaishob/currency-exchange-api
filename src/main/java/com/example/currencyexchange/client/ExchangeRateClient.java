package com.example.currencyexchange.client;

import com.example.currencyexchange.client.dto.ExternalExchangeRateResponse;

public interface ExchangeRateClient {

    ExternalExchangeRateResponse getLatestRate(String baseCurrency, String targetCurrency);
}
