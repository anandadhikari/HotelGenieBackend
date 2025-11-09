package com.genie.hotel_genie_backend.recommendation.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * Ollama implementation of the AI provider
 * Ollama runs locally and supports various open-source models
 */
@Slf4j
@Component
@Qualifier("ollamaProvider")
public class OllamaProvider implements AiProvider {
    
    private final ChatClient chatClient;
    
    @Value("${app.ai.ollama.enabled:false}")
    private boolean enabled;
    
    private static final String SYSTEM_PROMPT = """
        You are a helpful AI assistant for a hotel management system.
        Your role is to provide helpful and accurate information about hotel rooms, bookings, and services.
        Be concise, professional, and friendly in your responses.
        If you don't know the answer, say that you don't know rather than making something up.
        """;
    
    @Autowired
    public OllamaProvider(@Lazy @Qualifier("ollamaChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
        log.info("Initialized OllamaProvider with client: {}", 
            chatClient != null ? chatClient.getClass().getSimpleName() : "null");
    }
    
    @Override
    public String generateResponse(String prompt) throws AiServiceException {
        if (!enabled) {
            throw new AiServiceException("Ollama provider is disabled");
        }
        
        try {
            // Create the full prompt with system message and user input
            String fullPrompt = SYSTEM_PROMPT + "\n\nUser: " + prompt + "\nAssistant: ";
            
            log.debug("Sending prompt to Ollama: {}", fullPrompt);
            String response = chatClient.call(fullPrompt);
            log.debug("Received response from Ollama");
            return response;
            
        } catch (Exception e) {
            String errorMsg = "Error calling Ollama API: " + e.getMessage();
            log.error(errorMsg, e);
            throw new AiServiceException(errorMsg, e);
        }
    }
    
    @Override
    public boolean isAvailable() {
        return enabled && chatClient != null;
    }
    
    @Override
    public String getProviderName() {
        return "Ollama";
    }
}
