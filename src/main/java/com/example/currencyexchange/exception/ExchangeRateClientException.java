package com.example.currencyexchange.exception;

public class ExchangeRateClientException extends RuntimeException {

    public ExchangeRateClientException(String message) {
        super(message);
    }

    public ExchangeRateClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
