package com.eventhubindia.common.exception;

/**
 * Thrown when a request is well-formed but violates a business rule
 * (e.g. "email already registered", "booking already accepted").
 * Maps to HTTP 400/409 in the GlobalExceptionHandler.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
