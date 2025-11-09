package com.genie.hotel_genie_backend.service.ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.ChatClient;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenAiProviderTest {

    @Mock
    private ChatClient chatClient;

    @InjectMocks
    private OpenAiProvider openAiProvider;

    @BeforeEach
    void setUp() {
        // Reset enabled flag for each test
        ReflectionTestUtils.setField(openAiProvider, "enabled", true);
    }

    @Test
    void generateResponse_Success() {
        String prompt = "Test prompt";
        String expectedResponse = "OpenAI response";
        when(chatClient.call(prompt)).thenReturn(expectedResponse);

        String actualResponse = openAiProvider.generateResponse(prompt);

        assertEquals(expectedResponse, actualResponse);
        verify(chatClient, times(1)).call(prompt);
    }

    @Test
    void generateResponse_ProviderDisabled_ThrowsException() {
        ReflectionTestUtils.setField(openAiProvider, "enabled", false);

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            openAiProvider.generateResponse("Test prompt");
        });

        assertEquals("OpenAI provider is disabled", exception.getMessage());
        verify(chatClient, never()).call(anyString());
    }

    @Test
    void generateResponse_ChatClientThrowsException_ThrowsAiServiceException() {
        String prompt = "Test prompt";
        when(chatClient.call(prompt)).thenThrow(new RuntimeException("API error"));

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            openAiProvider.generateResponse(prompt);
        });

        assertTrue(exception.getMessage().contains("OpenAI service error: API error"));
        verify(chatClient, times(1)).call(prompt);
    }

    @Test
    void isAvailable_Enabled_ReturnsTrue() {
        ReflectionTestUtils.setField(openAiProvider, "enabled", true);
        assertTrue(openAiProvider.isAvailable());
    }

    @Test
    void isAvailable_Disabled_ReturnsFalse() {
        ReflectionTestUtils.setField(openAiProvider, "enabled", false);
        assertFalse(openAiProvider.isAvailable());
    }

    @Test
    void getProviderName_ReturnsOpenAI() {
        assertEquals("OpenAI", openAiProvider.getProviderName());
    }
}
