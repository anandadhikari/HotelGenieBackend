package com.genie.hotel_genie_backend.shared.exception;

public class ResourceNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {

        super(message);
    }
}