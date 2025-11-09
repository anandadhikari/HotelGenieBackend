package com.genie.hotel_genie_backend.recommendation.service;

import com.genie.hotel_genie_backend.recommendation.dto.RecommendationResponseDto;

import java.time.LocalDate;
import java.util.Map;

public interface RecommendationService {
    Map<String, Object> getRecommendation(String startDate, String endDate, int minOccupancy, String preferences);
    RecommendationResponseDto recommendRooms(LocalDate startDate, LocalDate endDate, int minOccupancy, String clientPreferences);
}