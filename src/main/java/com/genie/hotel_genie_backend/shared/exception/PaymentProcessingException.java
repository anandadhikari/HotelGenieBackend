package com.genie.hotel_genie_backend.shared.exception;

import org.springframework.http.HttpStatus;

public class PaymentProcessingException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final HttpStatus status;

    public PaymentProcessingException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
