package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.config.JwtAuthenticationFilter;
import com.genie.hotel_genie_backend.service.ai.AiProvider;
import com.genie.hotel_genie_backend.service.ai.AiProviderFactory;
import com.genie.hotel_genie_backend.service.ai.AiServiceException;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils; // Updated import
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiTestController.class)
@Import({JwtUtils.class, JwtAuthenticationFilter.class}) // JwtUtils.class refers to the imported class
class AiTestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AiProviderFactory aiProviderFactory;

    @Test
    void listProviders_Success() throws Exception {
        // Mock @Value fields
        ReflectionTestUtils.setField(aiProviderFactory, "defaultProvider", "openai");
        ReflectionTestUtils.setField(aiProviderFactory, "fallbackEnabled", true);

        mockMvc.perform(get("/api/ai/providers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultProvider").value("openai"))
                .andExpect(jsonPath("$.fallbackEnabled").value(true))
                .andExpect(jsonPath("$.availableProviders[0]").value("openai"))
                .andExpect(jsonPath("$.availableProviders[1]").value("ollama"));
    }

    @Test
    void testProvider_Success() throws Exception {
        String providerName = "openai";
        String prompt = "Hello AI";
        String aiResponse = "AI says: Hello!";

        AiProvider mockAiProvider = mock(AiProvider.class);
        when(mockAiProvider.generateResponse(prompt)).thenReturn(aiResponse);
        when(aiProviderFactory.getProvider(providerName)).thenReturn(mockAiProvider);

        mockMvc.perform(post("/api/ai/test/{provider}", providerName)
                        .param("prompt", prompt)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value(providerName))
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.response").value(aiResponse));
    }

    @Test
    void testProvider_ProviderNotFound() throws Exception {
        String providerName = "unknown";
        String prompt = "Hello AI";

        when(aiProviderFactory.getProvider(providerName))
                .thenThrow(new AiServiceException("Unknown AI provider: " + providerName));

        mockMvc.perform(post("/api/ai/test/{provider}", providerName)
                        .param("prompt", prompt)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.provider").value(providerName))
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Unknown AI provider: " + providerName));
    }

    @Test
    void getRecommendation_Success() throws Exception {
        String startDate = "2023-01-01";
        String endDate = "2023-01-05";
        int minOccupancy = 2;
        String preferences = "quiet, sea view";
        String aiRecommendation = "Room 101 is perfect for you.";

        AiProvider mockAiProvider = mock(AiProvider.class);
        when(mockAiProvider.getProviderName()).thenReturn("openai");
        when(mockAiProvider.generateResponse(anyString())).thenReturn(aiRecommendation);
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);

        mockMvc.perform(post("/api/ai/recommend")
                        .param("startDate", startDate)
                        .param("endDate", endDate)
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .param("preferences", preferences)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("openai"))
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.recommendation").value(aiRecommendation));
    }

    @Test
    void getRecommendation_AiServiceException() throws Exception {
        String startDate = "2023-01-01";
        String endDate = "2023-01-05";
        int minOccupancy = 2;
        String preferences = "quiet, sea view";

        AiProvider mockAiProvider = mock(AiProvider.class);
        when(mockAiProvider.getProviderName()).thenReturn("openai");
        when(mockAiProvider.generateResponse(anyString()))
                .thenThrow(new AiServiceException("AI service is down"));
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);

        mockMvc.perform(post("/api/ai/recommend")
                        .param("startDate", startDate)
                        .param("endDate", endDate)
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .param("preferences", preferences)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("AI service is down"));
    }
}
