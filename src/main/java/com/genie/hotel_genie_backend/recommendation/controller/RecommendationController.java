package com.genie.hotel_genie_backend.recommendation.controller;

import com.genie.hotel_genie_backend.recommendation.dto.RecommendationResponseDto;
import com.genie.hotel_genie_backend.recommendation.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommendations")
@Tag(name = "Recommendation API", description = "Endpoints for getting room recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    @Operation(
            summary = "Recommend a room",
            description = "Uses AI to recommend the best room based on availability and client preferences.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Room recommendation generated successfully",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = RecommendationResponseDto.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid input parameters"
                    ),
                    @ApiResponse(
                            responseCode = "503",
                            description = "Recommendation service is currently unavailable"
                    )
            }
    )
    public ResponseEntity<RecommendationResponseDto> recommendRoom(
            @Parameter(description = "Start date of the booking (format: yyyy-MM-dd)", required = true, example = "2023-10-01")
            @RequestParam String startDate,

            @Parameter(description = "End date of the booking (format: yyyy-MM-dd)", required = true, example = "2023-10-05")
            @RequestParam String endDate,

            @Parameter(description = "Minimum occupancy required for the room", required = true, example = "2")
            @RequestParam int minOccupancy,

            @Parameter(description = "Client preferences for the room (e.g., 'quiet', 'near elevator')", required = true, example = "quiet, sea view")
            @RequestParam String preferences
    ) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        if (minOccupancy <= 0) {
            throw new IllegalArgumentException("Minimum occupancy must be greater than 0");
        }
        if (preferences == null || preferences.trim().isEmpty()) {
            throw new IllegalArgumentException("Preferences cannot be empty");
        }
        
        RecommendationResponseDto response = recommendationService.recommendRooms(start, end, minOccupancy, preferences);
        return ResponseEntity.ok(response);
    }
}