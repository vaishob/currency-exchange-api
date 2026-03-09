package com.example.currencyexchange.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.currencyexchange.cache.ExchangeRateCache;
import com.example.currencyexchange.client.ExchangeRateClient;
import com.example.currencyexchange.client.dto.ExternalExchangeRateResponse;
import com.example.currencyexchange.dto.ExchangeRateResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultCurrencyExchangeServiceTest {

    @Mock
    private ExchangeRateClient exchangeRateClient;

    @Mock
    private ExchangeRateCache exchangeRateCache;

    @Test
    void shouldReturnCachedResponseWhenAvailable() {
        ExchangeRateResponse cached = new ExchangeRateResponse("USD", "EUR", BigDecimal.valueOf(0.92), Instant.now(), true);
        when(exchangeRateCache.get("USD", "EUR")).thenReturn(Optional.of(cached));

        DefaultCurrencyExchangeService service = new DefaultCurrencyExchangeService(exchangeRateClient, exchangeRateCache);

        ExchangeRateResponse response = service.getExchangeRate("usd", "eur");

        assertThat(response).isEqualTo(cached);
        verifyNoInteractions(exchangeRateClient);
    }

    @Test
    void shouldFetchAndCacheResponseWhenCacheMisses() {
        ExternalExchangeRateResponse external = new ExternalExchangeRateResponse(
                "USD",
                Instant.parse("2026-03-09T00:00:00Z"),
                Map.of("EUR", BigDecimal.valueOf(0.92)));
        ExchangeRateResponse uncached = new ExchangeRateResponse("USD", "EUR", BigDecimal.valueOf(0.92), Instant.parse("2026-03-09T00:00:00Z"), false);

        when(exchangeRateCache.get("USD", "EUR")).thenReturn(Optional.empty());
        when(exchangeRateClient.getLatestRate("USD", "EUR")).thenReturn(external);
        when(exchangeRateCache.put(uncached)).thenReturn(uncached);

        DefaultCurrencyExchangeService service = new DefaultCurrencyExchangeService(exchangeRateClient, exchangeRateCache);

        ExchangeRateResponse response = service.getExchangeRate("usd", "eur");

        assertThat(response).isEqualTo(uncached);
    }
}
