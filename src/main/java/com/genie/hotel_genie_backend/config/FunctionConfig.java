package com.genie.hotel_genie_backend.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.Message;

import java.util.function.Function;

@Configuration
@Profile("!test") // Exclude from tests to prevent conflicts
@EnableAutoConfiguration(exclude = {ContextFunctionCatalogAutoConfiguration.class})
@ConditionalOnProperty(name = "spring.cloud.function.enabled", havingValue = "true", matchIfMissing = false)
public class FunctionConfig {
    
    @Bean
    @Primary
    public Function<Message<String>, String> echo() {
        return message -> message.getPayload();
    }
    
    // Add other function beans here as needed
}
