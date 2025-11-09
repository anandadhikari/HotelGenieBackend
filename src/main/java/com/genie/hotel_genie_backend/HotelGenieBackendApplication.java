package com.genie.hotel_genie_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.ai.autoconfigure.ollama.OllamaAutoConfiguration;
import org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration;

@SpringBootApplication
@EnableAutoConfiguration(exclude = {OllamaAutoConfiguration.class, OpenAiAutoConfiguration.class})
public class HotelGenieBackendApplication {

    public static void main(String[] args) {

        SpringApplication.run(HotelGenieBackendApplication.class, args);

    }

}
