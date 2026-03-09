package com.example.currencyexchange.cache;

import com.example.currencyexchange.dto.ExchangeRateResponse;
import java.util.Optional;

public interface ExchangeRateCache {

    Optional<ExchangeRateResponse> get(String baseCurrency, String targetCurrency);

    ExchangeRateResponse put(ExchangeRateResponse response);
}
