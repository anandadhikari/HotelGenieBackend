package com.genie.hotel_genie_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.dto.AiStructuredResponse;
import com.genie.hotel_genie_backend.dto.RecommendationResponseDto;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.exception.AiServiceUnavailableException;
import com.genie.hotel_genie_backend.repository.RoomRepository;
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

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private AiProviderFactory aiProviderFactory;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private RecommendationService recommendationService;

    private Room room1;
    private Room room2;
    private AiProvider mockAiProvider;

    private final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    private final LocalDate END_DATE = LocalDate.of(2023, 1, 5);
    private final int MIN_OCCUPANCY = 2;
    private final String CLIENT_PREFERENCES = "quiet, sea view";

    @BeforeEach
    void setUp() {
        room1 = new Room("101", 1, 2, true, 10000L, "Standard", true, false, true, true, false, "TV, AC", 4.0, "Couple");
        room2 = new Room("102", 1, 3, true, 15000L, "Deluxe", false, true, true, true, false, "TV, AC, Balcony", 4.5, "Family");

        mockAiProvider = mock(AiProvider.class);
        when(mockAiProvider.getProviderName()).thenReturn("OpenAI");

        // Set @Value fields using reflection
        ReflectionTestUtils.setField(recommendationService, "fallbackEnabled", true);
        ReflectionTestUtils.setField(recommendationService, "fallbackMessage", "Fallback message: ");
        ReflectionTestUtils.setField(recommendationService, "aiRecommendationEnabled", true);
    }

    @Test
    void recommendRooms_AiSuccess() throws IOException {
        List<Room> availableRooms = Arrays.asList(room1, room2);
        AiStructuredResponse aiStructuredResponse = new AiStructuredResponse();
        aiStructuredResponse.setMessage("AI recommends these rooms.");
        aiStructuredResponse.setRecommendedRoomNrs(List.of("101"));

        when(roomRepository.findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY)).thenReturn(availableRooms);
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);
        when(mockAiProvider.generateResponse(anyString())).thenReturn("{\"message\": \"AI recommends these rooms.\", \"recommendedRoomNrs\": [\"101\"]}");
        when(objectMapper.readValue(anyString(), eq(AiStructuredResponse.class))).thenReturn(aiStructuredResponse);

        RecommendationResponseDto result = recommendationService.recommendRooms(START_DATE, END_DATE, MIN_OCCUPANCY, CLIENT_PREFERENCES);

        assertNotNull(result);
        assertTrue(result.isAiGenerated());
        assertEquals("OpenAI", result.getProvider());
        assertEquals("AI recommends these rooms.", result.getMessage());
        assertEquals(1, result.getRooms().size());
        assertEquals("101", result.getRooms().get(0).getRoom().getRoomNr());

        verify(roomRepository, times(1)).findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY);
        verify(aiProviderFactory, times(1)).getProvider();
        verify(mockAiProvider, times(1)).generateResponse(anyString());
        verify(objectMapper, times(1)).readValue(anyString(), eq(AiStructuredResponse.class));
    }

    @Test
    void recommendRooms_AiSuccess_NoSpecificRecommendations_ReturnsAllAvailable() throws IOException {
        List<Room> availableRooms = Arrays.asList(room1, room2);
        AiStructuredResponse aiStructuredResponse = new AiStructuredResponse();
        aiStructuredResponse.setMessage("AI found some rooms.");
        aiStructuredResponse.setRecommendedRoomNrs(Collections.emptyList()); // No specific rooms recommended

        when(roomRepository.findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY)).thenReturn(availableRooms);
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);
        when(mockAiProvider.generateResponse(anyString())).thenReturn("{\"message\": \"AI found some rooms.\", \"recommendedRoomNrs\": []}");
        when(objectMapper.readValue(anyString(), eq(AiStructuredResponse.class))).thenReturn(aiStructuredResponse);

        RecommendationResponseDto result = recommendationService.recommendRooms(START_DATE, END_DATE, MIN_OCCUPANCY, CLIENT_PREFERENCES);

        assertNotNull(result);
        assertTrue(result.isAiGenerated());
        assertEquals("OpenAI", result.getProvider());
        assertEquals("AI found some rooms.", result.getMessage());
        assertEquals(2, result.getRooms().size()); // Should return all available rooms
        assertEquals("101", result.getRooms().get(0).getRoom().getRoomNr());
        assertEquals("102", result.getRooms().get(1).getRoom().getRoomNr());
    }

    @Test
    void recommendRooms_AiServiceException_FallbackEnabled_ReturnsFallbackResponse() throws IOException {
        List<Room> availableRooms = Arrays.asList(room1, room2);

        when(roomRepository.findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY)).thenReturn(availableRooms);
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);
        when(mockAiProvider.generateResponse(anyString())).thenThrow(new AiServiceException("AI provider error"));

        RecommendationResponseDto result = recommendationService.recommendRooms(START_DATE, END_DATE, MIN_OCCUPANCY, CLIENT_PREFERENCES);

        assertNotNull(result);
        assertFalse(result.isAiGenerated());
        assertEquals("Fallback", result.getProvider());
        assertTrue(result.getMessage().startsWith("Fallback message:"));
        assertEquals(2, result.getRooms().size());

        verify(roomRepository, times(1)).findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY);
        verify(aiProviderFactory, times(1)).getProvider();
        verify(mockAiProvider, times(1)).generateResponse(anyString());
        verifyNoInteractions(objectMapper);
    }

    @Test
    void recommendRooms_AiServiceException_FallbackDisabled_ThrowsAiServiceUnavailableException() throws IOException {
        ReflectionTestUtils.setField(recommendationService, "fallbackEnabled", false);
        List<Room> availableRooms = Arrays.asList(room1, room2);

        when(roomRepository.findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY)).thenReturn(availableRooms);
        when(aiProviderFactory.getProvider()).thenReturn(mockAiProvider);
        when(mockAiProvider.generateResponse(anyString())).thenThrow(new AiServiceException("AI provider error"));

        AiServiceUnavailableException exception = assertThrows(AiServiceUnavailableException.class, () -> {
            recommendationService.recommendRooms(START_DATE, END_DATE, MIN_OCCUPANCY, CLIENT_PREFERENCES);
        });

        assertEquals("Our recommendation service is currently unavailable. Please try again later.", exception.getMessage());

        verify(roomRepository, times(1)).findAvailableRooms(START_DATE, END_DATE, MIN_OCCUPANCY);
        verify(aiProviderFactory, times(1)).getProvider();
        verify(mockAiProvider, times(1)).generateResponse(anyString());
        verifyNoInteractions(objectMapper);
    }
}
