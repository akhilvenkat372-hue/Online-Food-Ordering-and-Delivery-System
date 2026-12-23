package com.wipro.common.exception;

/**
 * Raised for invalid business rules (mapped to HTTP 400).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
