package com.example.currencyexchange.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalExchangeRateResponse(
        String base,
        Instant date,
        Map<String, BigDecimal> rates
) {
}
