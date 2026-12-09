package com.blockhire.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown for expected, user-facing failures (duplicate email, bad
 * credentials, invalid role, etc). GlobalExceptionHandler converts
 * these into clean ApiResponse.error(...) bodies with the right status.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}