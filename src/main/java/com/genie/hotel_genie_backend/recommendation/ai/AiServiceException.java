package com.genie.hotel_genie_backend.recommendation.ai;

/**
 * Exception thrown when an AI service encounters an error
 */
public class AiServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public AiServiceException(String message) {
        super(message);
    }
    
    public AiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
