package com.genie.hotel_genie_backend.recommendation.ai;

/**
 * Interface for AI service providers
 * Supports multiple AI backends (OpenAI, Gemini, Ollama)
 */
public interface AiProvider {
    /**
     * Generate a response based on the provided prompt
     * 
     * @param prompt The input prompt for the AI
     * @return The AI-generated response
     * @throws AiServiceException if the service encounters an error
     */
    String generateResponse(String prompt) throws AiServiceException;
    
    /**
     * Check if the AI provider is available
     * 
     * @return true if the provider is available, false otherwise
     */
    boolean isAvailable();
    
    /**
     * Get the name of the AI provider
     * 
     * @return The provider name
     */
    String getProviderName();
}