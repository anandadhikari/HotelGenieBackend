package com.genie.hotel_genie_backend.exception;

public class ResourceNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {

        super(message);
    }
}