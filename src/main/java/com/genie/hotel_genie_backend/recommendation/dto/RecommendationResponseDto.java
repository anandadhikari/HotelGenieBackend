package com.genie.hotel_genie_backend.recommendation.dto;

import com.genie.hotel_genie_backend.room.dto.RoomDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for AI recommendation responses
 * Returns structured data with AI-generated message and available rooms
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponseDto {
    
    /**
     * AI-generated recommendation message or fallback message
     */
    private String message;
    
    /**
     * List of available rooms that match the criteria
     */
    private List<RoomDto> rooms;
    
    /**
     * Indicates whether the recommendation was AI-generated or a fallback
     */
    private boolean aiGenerated;
    
    /**
     * The AI provider used (e.g., "OpenAI", "Gemini", "Fallback")
     */
    private String provider;
}
