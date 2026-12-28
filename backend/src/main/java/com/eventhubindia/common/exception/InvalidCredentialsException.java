package com.eventhubindia.common.exception;

/**
 * Thrown specifically for authentication failures (bad email/password,
 * inactive account, invalid/expired token). Always maps to HTTP 401,
 * distinct from BusinessRuleException (409) which is for things like
 * duplicate registration or state conflicts.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
