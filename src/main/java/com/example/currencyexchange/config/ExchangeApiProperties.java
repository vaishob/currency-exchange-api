package com.example.currencyexchange.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "exchange.api")
public record ExchangeApiProperties(String baseUrl, String apiKey) {
}
