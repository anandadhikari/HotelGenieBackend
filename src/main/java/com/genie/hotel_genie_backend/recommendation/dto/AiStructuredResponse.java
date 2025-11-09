package com.genie.hotel_genie_backend.recommendation.dto;

import lombok.Data;
import java.util.List;

/**
 * DTO for the structured response from the AI service.
 * Contains the recommendation message and a list of recommended room numbers.
 */
@Data
public class AiStructuredResponse {
    private String message;
    private List<String> recommendedRoomNrs;
}
