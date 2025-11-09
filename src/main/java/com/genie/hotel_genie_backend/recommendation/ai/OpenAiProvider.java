package com.genie.hotel_genie_backend.recommendation.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * OpenAI implementation of the AI provider
 */
@Slf4j
@Component
@Qualifier("openAiProvider")
public class OpenAiProvider implements AiProvider {
    
    private final ChatClient chatClient;
    
    @Value("${app.ai.openai.enabled:true}")
    private boolean enabled;
    
    @Autowired
    public OpenAiProvider(@Lazy ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    @Override
    public String generateResponse(String prompt) throws AiServiceException {
        if (!enabled) {
            throw new AiServiceException("OpenAI provider is disabled");
        }
        
        try {
            log.debug("Sending prompt to OpenAI: {}", prompt);
            String response = chatClient.call(prompt);
            log.debug("Received response from OpenAI");
            return response;
        } catch (Exception e) {
            log.error("OpenAI service error: {}", e.getMessage());
            throw new AiServiceException("OpenAI service error: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isAvailable() {
        return enabled;
    }
    
    @Override
    public String getProviderName() {
        return "OpenAI";
    }
}
