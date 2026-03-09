package com.example.currencyexchange.service;

import com.example.currencyexchange.dto.ExchangeRateResponse;

public interface CurrencyExchangeService {

    ExchangeRateResponse getExchangeRate(String baseCurrency, String targetCurrency);
}
