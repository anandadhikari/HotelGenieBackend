package com.genie.hotel_genie_backend.recommendation.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Factory for creating and managing AI providers
 * Supports switching between different AI services (OpenAI, Ollama)
 */
@Slf4j
@Component
public class AiProviderFactory {
    
    private final Map<String, AiProvider> providers = new HashMap<>();
    
    @Value("${app.ai.provider:openai}")
    private String defaultProvider;
    
    @Value("${app.ai.fallback.enabled:true}")
    private boolean fallbackEnabled;
    
    private final AiProvider openAiProvider;
    private final AiProvider ollamaProvider;
    
    public AiProviderFactory(
            @Qualifier("openAiProvider") AiProvider openAiProvider,
            @Qualifier("ollamaProvider") AiProvider ollamaProvider) {
        this.openAiProvider = openAiProvider;
        this.ollamaProvider = ollamaProvider;
    }
    
    @PostConstruct
    public void init() {
        providers.put("openai", openAiProvider);
        providers.put("ollama", ollamaProvider);
        
        log.info("AI Provider Factory initialized with {} providers", providers.size());
        log.info("Default provider: {}", defaultProvider);
        log.info("Fallback enabled: {}", fallbackEnabled);
    }
    
    /**
     * Get the default AI provider as configured
     * 
     * @return The configured AI provider
     * @throws AiServiceException if the provider is not available
     */
    public AiProvider getProvider() {
        return getProvider(defaultProvider);
    }
    
    /**
     * Get a specific AI provider by name
     * 
     * @param providerName The name of the provider (openai, ollama)
     * @return The requested AI provider
     * @throws AiServiceException if the provider is not found or unavailable
     */
    public AiProvider getProvider(String providerName) {
        if (providerName == null || providerName.trim().isEmpty()) {
            throw new AiServiceException("Provider name cannot be empty");
        }
        
        AiProvider provider = providers.get(providerName.toLowerCase().trim());
        
        if (provider == null) {
            throw new AiServiceException("Unknown AI provider: " + providerName + 
                    ". Available providers: " + String.join(", ", providers.keySet()));
        }
        
        if (!provider.isAvailable()) {
            String errorMsg = "AI provider is not available: " + providerName;
            log.warn(errorMsg);
            
            // Try fallback to other providers if enabled
            if (fallbackEnabled) {
                log.info("Attempting to find fallback provider...");
                AiProvider fallbackProvider = findAvailableProvider(providerName);
                if (fallbackProvider != null) {
                    log.info("Using fallback provider: {}", fallbackProvider.getProviderName());
                    return fallbackProvider;
                }
            }
            
            throw new AiServiceException(errorMsg);
        }
        
        return provider;
    }
    
    /**
     * Get a list of all available provider names
     * 
     * @return List of available provider names
     */
    public List<String> getAvailableProviders() {
        return providers.entrySet().stream()
                .filter(entry -> entry.getValue().isAvailable())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Check if a specific provider is available
     * 
     * @param providerName The name of the provider to check
     * @return true if the provider is available, false otherwise
     */
    public boolean isProviderAvailable(String providerName) {
        AiProvider provider = providers.get(providerName.toLowerCase());
        return provider != null && provider.isAvailable();
    }
    
    /**
     * Find an available provider, excluding the specified one
     * 
     * @param excludeProvider The provider to exclude from the search
     * @return An available provider, or null if none found
     */
    private AiProvider findAvailableProvider(String excludeProvider) {
        return providers.entrySet().stream()
                .filter(entry -> !entry.getKey().equalsIgnoreCase(excludeProvider))
                .filter(entry -> entry.getValue().isAvailable())
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }
}
