package com.genie.hotel_genie_backend.shared.exception;

public class PasswordChangeIllegalArgumentException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PasswordChangeIllegalArgumentException(String message) {

        super(message);
    }
}
