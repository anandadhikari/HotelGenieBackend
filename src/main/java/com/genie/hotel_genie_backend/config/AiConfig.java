package com.genie.hotel_genie_backend.config;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration for AI providers
 * Currently configured for OpenAI and Ollama ChatModels
 */
@Configuration
public class AiConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "openai")
    public ChatClient openAiChatClient(OpenAiApi openAiApi) {
        return new OpenAiChatClient(openAiApi);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "openai")
    @ConditionalOnMissingBean
    public OpenAiApi openAiApi(@Value("${spring.ai.openai.api-key}") String apiKey) {
        return new OpenAiApi(apiKey);
    }

    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "ollama")
    public ChatClient ollamaChatClient(OllamaApi ollamaApi, @Value("${spring.ai.ollama.chat.model}") String model) {
        return new OllamaChatClient(ollamaApi).withModel(model);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "ollama")
    @ConditionalOnMissingBean
    public OllamaApi ollamaApi(@Value("${spring.ai.ollama.base-url}") String baseUrl) {
        return new OllamaApi(baseUrl);
    }
}
