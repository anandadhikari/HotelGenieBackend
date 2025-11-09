package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.service.ai.AiProvider;
import com.genie.hotel_genie_backend.service.ai.AiProviderFactory;
import com.genie.hotel_genie_backend.service.ai.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private AiProviderFactory aiProviderFactory;

    @InjectMocks
    private AiService aiService;

    private AiProvider mockOpenAiProvider;
    private AiProvider mockOllamaProvider;

    @BeforeEach
    void setUp() {
        // Set @Value fields using reflection
        ReflectionTestUtils.setField(aiService, "defaultProvider", "openai");
        ReflectionTestUtils.setField(aiService, "fallbackEnabled", true);

        // Mock individual providers
        mockOpenAiProvider = mock(AiProvider.class);
        lenient().when(mockOpenAiProvider.getProviderName()).thenReturn("openai"); // Changed to lenient
        mockOllamaProvider = mock(AiProvider.class);
        lenient().when(mockOllamaProvider.getProviderName()).thenReturn("ollama"); // Changed to lenient

        // Stubbing for aiProviderFactory.getAvailableProviders() which is called by AiService.getAvailableProviders()
        lenient().when(aiProviderFactory.getAvailableProviders()).thenReturn(List.of("openai", "ollama"));
    }

    @Test
    void getActiveProvider_ReturnsDefaultProvider() {
        String activeProvider = aiService.getActiveProvider();
        assertEquals("openai", activeProvider);
    }

    @Test
    void generateResponse_DefaultProvider_Success() {
        String prompt = "Hello";
        String expectedResponse = "AI says hello";

        when(aiProviderFactory.getProvider()).thenReturn(mockOpenAiProvider);
        when(mockOpenAiProvider.generateResponse(prompt)).thenReturn(expectedResponse);

        String actualResponse = aiService.generateResponse(prompt);

        assertEquals(expectedResponse, actualResponse);
        verify(aiProviderFactory, times(1)).getProvider();
        verify(mockOpenAiProvider, times(1)).generateResponse(prompt);
    }

    @Test
    void generateResponse_DefaultProvider_ThrowsException() {
        String prompt = "Hello";
        when(aiProviderFactory.getProvider()).thenThrow(new AiServiceException("Provider unavailable"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> aiService.generateResponse(prompt));
        assertTrue(exception.getMessage().contains("Failed to generate AI response: Provider unavailable"));
        verify(aiProviderFactory, times(1)).getProvider();
        verify(mockOpenAiProvider, never()).generateResponse(anyString());
    }

    @Test
    void generateResponseWithProvider_SpecificProvider_Success() {
        String providerName = "ollama";
        String prompt = "How are you?";
        String expectedResponse = "I'm fine, thank you.";

        when(aiProviderFactory.getProvider(providerName)).thenReturn(mockOllamaProvider);
        when(mockOllamaProvider.generateResponse(prompt)).thenReturn(expectedResponse);

        Map<String, Object> result = aiService.generateResponseWithProvider(providerName, prompt);

        assertNotNull(result);
        assertEquals("ollama", result.get("provider"));
        assertEquals("success", result.get("status"));
        assertEquals(expectedResponse, result.get("response"));
        verify(aiProviderFactory, times(1)).getProvider(providerName);
        verify(mockOllamaProvider, times(1)).generateResponse(prompt);
    }

    @Test
    void generateResponseWithProvider_SpecificProvider_ThrowsException() {
        String providerName = "ollama";
        String prompt = "How are you?";
        when(aiProviderFactory.getProvider(providerName)).thenThrow(new AiServiceException("Ollama is down"));

        Map<String, Object> result = aiService.generateResponseWithProvider(providerName, prompt);

        assertNotNull(result);
        assertEquals(providerName, result.get("provider"));
        assertEquals("error", result.get("status"));
        assertTrue(((String) result.get("message")).contains("Ollama is down"));
        verify(aiProviderFactory, times(1)).getProvider(providerName);
        verify(mockOllamaProvider, never()).generateResponse(anyString());
    }
}
