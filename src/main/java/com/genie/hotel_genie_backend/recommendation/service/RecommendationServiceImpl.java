package com.genie.hotel_genie_backend.recommendation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.recommendation.ai.AiProvider;
import com.genie.hotel_genie_backend.recommendation.ai.AiProviderFactory;
import com.genie.hotel_genie_backend.recommendation.ai.AiServiceException;
import com.genie.hotel_genie_backend.recommendation.dto.AiStructuredResponse;
import com.genie.hotel_genie_backend.recommendation.dto.RecommendationResponseDto;
import com.genie.hotel_genie_backend.room.dto.RoomDto;
import com.genie.hotel_genie_backend.room.model.Room;
import com.genie.hotel_genie_backend.exception.AiServiceUnavailableException;
import com.genie.hotel_genie_backend.room.repository.RoomRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Value("${app.recommendation.fallback.enabled:true}")
    private boolean fallbackEnabled;

    @Value("${app.recommendation.fallback.message:Our AI-powered recommendation service is currently unavailable. Here are some available rooms that might interest you:}")
    private String fallbackMessage;
    
    @Value("${app.recommendation.ai.enabled:true}")
    private boolean aiRecommendationEnabled;
    
    private static final String NO_ROOMS_AVAILABLE_MSG = "No rooms available for the selected dates and occupancy. Please try different dates or contact us for assistance.";
    private static final String SERVICE_UNAVAILABLE_MSG = "We're currently unable to provide personalized recommendations. Please check back later or contact us for assistance.";

    private final RoomRepository roomRepository;
    private final AiProviderFactory aiProviderFactory;
    private final ObjectMapper objectMapper;

    @Autowired
    public RecommendationServiceImpl(
            RoomRepository roomRepository, 
            @Lazy AiProviderFactory aiProviderFactory,
            ObjectMapper objectMapper) {
        this.roomRepository = roomRepository;
        this.aiProviderFactory = aiProviderFactory;
        this.objectMapper = objectMapper;
    }

    // This method is no longer needed as recommendRooms provides a more complete flow
    @Override
    public Map<String, Object> getRecommendation(String startDate, String endDate, int minOccupancy, String preferences) {
        throw new UnsupportedOperationException("This method is deprecated. Use recommendRooms instead.");
    }

    /**
     * Provides room recommendations based on availability and client preferences.
     * Returns AI-generated recommendations or a fallback message with available rooms.
     * 
     * @param startDate Start date of the stay.
     * @param endDate End date of the stay.
     * @param minOccupancy Minimum occupancy required.
     * @param clientPreferences Client's room preferences.
     * @return RecommendationResponseDto containing the recommendations.
     */
    @Override
    public RecommendationResponseDto recommendRooms(LocalDate startDate, LocalDate endDate, int minOccupancy, String clientPreferences) {
        // Input validation
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Invalid date range provided");
        }
        if (minOccupancy <= 0) {
            throw new IllegalArgumentException("Minimum occupancy must be greater than 0");
        }
        if (clientPreferences == null || clientPreferences.trim().isEmpty()) {
            throw new IllegalArgumentException("Client preferences cannot be empty");
        }

        // Fetch available rooms from the database first
        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);
        
        if (availableRooms.isEmpty()) {
            log.info("No rooms available for the selected dates and occupancy");
            return new RecommendationResponseDto(
                    NO_ROOMS_AVAILABLE_MSG,
                    new ArrayList<>(),
                    false,
                    "None"
            );
        }

        // If AI recommendations are disabled, return basic room list
        if (!aiRecommendationEnabled) {
            log.info("AI recommendations are disabled, returning basic room list");
            return buildFallbackResponse(availableRooms, "System");
        }

        try {
            // Get the appropriate AI provider
            AiProvider aiProvider = aiProviderFactory.getProvider();
            String providerName = aiProvider.getProviderName();
            log.info("Using AI provider: {}", providerName);
            
            // Generate AI recommendations
            String aiInput = buildAiInput(availableRooms, clientPreferences);
            String aiResponse = aiProvider.generateResponse(aiInput);
            
            // Parse the structured JSON response from the AI
            AiStructuredResponse structuredResponse = objectMapper.readValue(aiResponse, AiStructuredResponse.class);
            List<String> recommendedRoomNrs = structuredResponse.getRecommendedRoomNrs();
            
            List<Room> recommendedRooms = availableRooms.stream()
                    .filter(room -> recommendedRoomNrs.contains(room.getRoomNr()))
                    .collect(Collectors.toList());

            // If no rooms were explicitly recommended, return all available rooms
            if (recommendedRooms.isEmpty()) {
                log.warn("AI response did not contain any valid room numbers. Returning all available rooms.");
                recommendedRooms = availableRooms;
            }
            
            // Return AI-generated response
            return new RecommendationResponseDto(
                    structuredResponse.getMessage(),
                    convertToRoomDtos(recommendedRooms),
                    true,
                    providerName
            );
                    
        } catch (AiServiceException | IOException e) {
            log.warn("AI service unavailable or failed to parse response: {}", e.getMessage());
            if (fallbackEnabled) {
                return buildFallbackResponse(availableRooms, "Fallback");
            }
            throw new AiServiceUnavailableException("Our recommendation service is currently unavailable. Please try again later.", e);
        } catch (Exception e) {
            log.error("Unexpected error generating recommendations: {}", e.getMessage(), e);
            if (fallbackEnabled) {
                return buildFallbackResponse(availableRooms, "Fallback");
            }
            throw e;
        }
    }

    private String buildAiInput(List<Room> availableRooms, String clientPreferences) {
        StringBuilder aiInput = new StringBuilder("Available rooms:\n");
        for (Room room : availableRooms) {
            aiInput.append(String.format(
                "Room %s: Type: %s, Floor: %d, Max Occupancy: %d, Price: $%.2f, Rating: %.1f, Sea View: %b, Balcony: %b, WiFi: %b, A/C: %b, Pet Friendly: %b, Amenities: %s, Preferred For: %s\n",
                room.getRoomNr(),
                room.getRoomType(),
                room.getFloor(),
                room.getMaxOccupancy(),
                room.getBasePrice() != null ? room.getBasePrice().doubleValue() / 100.0 : 0.0,
                room.getRating(),
                room.isHasSeaView(),
                room.isHasBalcony(),
                room.isHasWifi(),
                room.isHasAirConditioning(),
                room.isPetFriendly(),
                room.getAmenities(),
                room.getPreferredFor()
            ));
        }
        aiInput.append("\nClient preferences: ").append(clientPreferences);
        aiInput.append("\n\nPlease act as a hotel booking assistant. Your response must be a JSON object with two fields: 'message' and 'recommendedRoomNrs'. ")
               .append("The 'message' should be a friendly and helpful recommendation for the client, explaining your choices. ")
               .append("The 'recommendedRoomNrs' should be a list of room numbers that you recommend. ")
               .append("For example: {\"message\": \"I recommend Room 101...\", \"recommendedRoomNrs\": [\"101\", \"102\"]}");
        
        log.debug("AI Input: {}", aiInput);
        return aiInput.toString();
    }

    private RecommendationResponseDto buildFallbackResponse(List<Room> availableRooms, String provider) {
        log.warn("Using fallback response for recommendations");
        
        if (availableRooms == null || availableRooms.isEmpty()) {
            return new RecommendationResponseDto(
                    SERVICE_UNAVAILABLE_MSG,
                    new ArrayList<>(),
                    false,
                    provider
            );
        }

        String message = fallbackMessage + "\n\nWe found " + availableRooms.size() + 
                        " room(s) that match your criteria. Browse through the options below and " +
                        "contact our reservations team for bookings.";
        
        return new RecommendationResponseDto(
                message,
                convertToRoomDtos(availableRooms),
                false,
                provider
        );
    }
    
    private List<RoomDto> convertToRoomDtos(List<Room> rooms) {
        List<RoomDto> roomDtos = new ArrayList<>();
        for (Room room : rooms) {
            RoomDto dto = new RoomDto();
            dto.setRoom(room);
            dto.setPrice(room.getBasePrice() != null ? room.getBasePrice().doubleValue() / 100.0 : 0.0);
            roomDtos.add(dto);
        }
        return roomDtos;
    }
}
