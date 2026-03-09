package com.example.currencyexchange.service;

import com.example.currencyexchange.cache.ExchangeRateCache;
import com.example.currencyexchange.client.ExchangeRateClient;
import com.example.currencyexchange.client.dto.ExternalExchangeRateResponse;
import com.example.currencyexchange.dto.ExchangeRateResponse;
import java.time.Instant;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class DefaultCurrencyExchangeService implements CurrencyExchangeService {

    private final ExchangeRateClient exchangeRateClient;
    private final ExchangeRateCache exchangeRateCache;

    public DefaultCurrencyExchangeService(
            ExchangeRateClient exchangeRateClient,
            ExchangeRateCache exchangeRateCache) {
        this.exchangeRateClient = exchangeRateClient;
        this.exchangeRateCache = exchangeRateCache;
    }

    @Override
    public ExchangeRateResponse getExchangeRate(String baseCurrency, String targetCurrency) {
        String normalizedBase = normalize(baseCurrency);
        String normalizedTarget = normalize(targetCurrency);

        return exchangeRateCache.get(normalizedBase, normalizedTarget)
                .orElseGet(() -> fetchAndCache(normalizedBase, normalizedTarget));
    }

    private ExchangeRateResponse fetchAndCache(String baseCurrency, String targetCurrency) {
        ExternalExchangeRateResponse externalResponse = exchangeRateClient.getLatestRate(baseCurrency, targetCurrency);

        ExchangeRateResponse response = new ExchangeRateResponse(
                baseCurrency,
                targetCurrency,
                externalResponse.rates().get(targetCurrency),
                externalResponse.date() != null ? externalResponse.date() : Instant.now(),
                false);

        return exchangeRateCache.put(response);
    }

    private String normalize(String currency) {
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
