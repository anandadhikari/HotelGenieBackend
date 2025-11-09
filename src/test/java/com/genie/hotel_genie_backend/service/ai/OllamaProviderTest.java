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
class OllamaProviderTest {

    @Mock
    private ChatClient chatClient;

    @InjectMocks
    private OllamaProvider ollamaProvider;

    @BeforeEach
    void setUp() {
        // Reset enabled flag for each test
        ReflectionTestUtils.setField(ollamaProvider, "enabled", true);
    }

    @Test
    void generateResponse_Success() {
        String prompt = "Test prompt";
        String expectedResponse = "Ollama response";
        when(chatClient.call(anyString())).thenReturn(expectedResponse);

        String actualResponse = ollamaProvider.generateResponse(prompt);

        assertEquals(expectedResponse, actualResponse);
        verify(chatClient, times(1)).call(anyString());
    }

    @Test
    void generateResponse_ProviderDisabled_ThrowsException() {
        ReflectionTestUtils.setField(ollamaProvider, "enabled", false);

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            ollamaProvider.generateResponse("Test prompt");
        });

        assertEquals("Ollama provider is disabled", exception.getMessage());
        verify(chatClient, never()).call(anyString());
    }

    @Test
    void generateResponse_ChatClientThrowsException_ThrowsAiServiceException() {
        String prompt = "Test prompt";
        when(chatClient.call(anyString())).thenThrow(new RuntimeException("API error"));

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            ollamaProvider.generateResponse(prompt);
        });

        assertTrue(exception.getMessage().contains("Error calling Ollama API: API error"));
        verify(chatClient, times(1)).call(anyString());
    }

    @Test
    void isAvailable_EnabledAndChatClientNotNull_ReturnsTrue() {
        ReflectionTestUtils.setField(ollamaProvider, "enabled", true);
        assertTrue(ollamaProvider.isAvailable());
    }

    @Test
    void isAvailable_Disabled_ReturnsFalse() {
        ReflectionTestUtils.setField(ollamaProvider, "enabled", false);
        assertFalse(ollamaProvider.isAvailable());
    }

    @Test
    void isAvailable_ChatClientIsNull_ReturnsFalse() {
        // This scenario is less likely with @Autowired, but good to test
        OllamaProvider providerWithoutClient = new OllamaProvider(null);
        ReflectionTestUtils.setField(providerWithoutClient, "enabled", true);
        assertFalse(providerWithoutClient.isAvailable());
    }

    @Test
    void getProviderName_ReturnsOllama() {
        assertEquals("Ollama", ollamaProvider.getProviderName());
    }
}
