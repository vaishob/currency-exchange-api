package com.example.currencyexchange.cache;

import com.example.currencyexchange.config.CacheConfig;
import com.example.currencyexchange.dto.ExchangeRateResponse;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Component
public class SpringExchangeRateCache implements ExchangeRateCache {

    private final Cache cache;

    public SpringExchangeRateCache(CacheManager cacheManager) {
        this.cache = cacheManager.getCache(CacheConfig.EXCHANGE_RATE_CACHE);
    }

    @Override
    public Optional<ExchangeRateResponse> get(String baseCurrency, String targetCurrency) {
        if (cache == null) {
            return Optional.empty();
        }

        ExchangeRateResponse response = cache.get(buildKey(baseCurrency, targetCurrency), ExchangeRateResponse.class);
        if (response == null) {
            return Optional.empty();
        }

        return Optional.of(new ExchangeRateResponse(
                response.baseCurrency(),
                response.targetCurrency(),
                response.rate(),
                response.fetchedAt(),
                true));
    }

    @Override
    public ExchangeRateResponse put(ExchangeRateResponse response) {
        if (cache != null) {
            cache.put(buildKey(response.baseCurrency(), response.targetCurrency()), response);
        }
        return response;
    }

    private String buildKey(String baseCurrency, String targetCurrency) {
        return baseCurrency.toUpperCase(Locale.ROOT) + ":" + targetCurrency.toUpperCase(Locale.ROOT);
    }
}
