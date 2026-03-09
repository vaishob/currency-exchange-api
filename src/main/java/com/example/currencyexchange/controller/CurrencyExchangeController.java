package com.example.currencyexchange.controller;

import com.example.currencyexchange.dto.ExchangeRateResponse;
import com.example.currencyexchange.service.CurrencyExchangeService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/exchange-rates")
public class CurrencyExchangeController {

    private final CurrencyExchangeService currencyExchangeService;

    public CurrencyExchangeController(CurrencyExchangeService currencyExchangeService) {
        this.currencyExchangeService = currencyExchangeService;
    }

    @GetMapping
    public ExchangeRateResponse getExchangeRate(
            @RequestParam @NotBlank String base,
            @RequestParam @NotBlank String target) {
        return currencyExchangeService.getExchangeRate(base, target);
    }
}
