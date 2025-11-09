package com.genie.hotel_genie_backend.service.ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiProviderFactoryTest {

    @Mock
    private AiProvider openAiProvider;

    @Mock
    private AiProvider ollamaProvider;

    @InjectMocks
    private AiProviderFactory aiProviderFactory;

    @BeforeEach
    void setUp() {
        // Initialize @Value fields using ReflectionTestUtils
        ReflectionTestUtils.setField(aiProviderFactory, "defaultProvider", "openai");
        ReflectionTestUtils.setField(aiProviderFactory, "fallbackEnabled", true);

        // Mock provider names
        lenient().when(openAiProvider.getProviderName()).thenReturn("openai");
        lenient().when(ollamaProvider.getProviderName()).thenReturn("ollama");

        // Default lenient stubbing for isAvailable, can be overridden in tests
        lenient().when(openAiProvider.isAvailable()).thenReturn(true);
        lenient().when(ollamaProvider.isAvailable()).thenReturn(true);

        // Call @PostConstruct manually
        aiProviderFactory.init();
    }

    @Test
    void getProvider_DefaultProviderAvailable_ReturnsDefault() {
        // No specific stubbing needed here as lenient default is true
        AiProvider provider = aiProviderFactory.getProvider();

        assertNotNull(provider);
        assertEquals("openai", provider.getProviderName());
        verify(openAiProvider, times(1)).isAvailable();
        verify(ollamaProvider, never()).isAvailable(); // Ollama should not be checked
    }

    @Test
    void getProvider_DefaultProviderUnavailable_FallbackDisabled_ThrowsException() {
        when(openAiProvider.isAvailable()).thenReturn(false); // Override lenient default
        ReflectionTestUtils.setField(aiProviderFactory, "fallbackEnabled", false);
        aiProviderFactory.init(); // Re-initialize after changing availability

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            aiProviderFactory.getProvider();
        });

        assertEquals("AI provider is not available: openai", exception.getMessage());
        verify(openAiProvider, times(1)).isAvailable();
        verify(ollamaProvider, never()).isAvailable(); // Ollama should not be checked
    }

    @Test
    void getProvider_SpecificProviderUnavailable_FallbackDisabled_ThrowsException() {
        when(ollamaProvider.isAvailable()).thenReturn(false); // Override lenient default
        ReflectionTestUtils.setField(aiProviderFactory, "fallbackEnabled", false);
        aiProviderFactory.init(); // Re-initialize after changing availability

        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            aiProviderFactory.getProvider("ollama");
        });

        assertEquals("AI provider is not available: ollama", exception.getMessage());
        verify(ollamaProvider, times(1)).isAvailable();
        verify(openAiProvider, never()).isAvailable();
    }

    @Test
    void getProvider_UnknownProvider_ThrowsException() {
        AiServiceException exception = assertThrows(AiServiceException.class, () -> {
            aiProviderFactory.getProvider("unknown");
        });

        assertTrue(exception.getMessage().startsWith("Unknown AI provider: unknown"));
    }

    @Test
    void isProviderAvailable_True() {
        when(openAiProvider.isAvailable()).thenReturn(true); // Ensure it's available
        aiProviderFactory.init(); // Re-initialize after changing availability
        assertTrue(aiProviderFactory.isProviderAvailable("openai"));
    }

    @Test
    void isProviderAvailable_Unknown() {
        assertFalse(aiProviderFactory.isProviderAvailable("unknown"));
    }
}
