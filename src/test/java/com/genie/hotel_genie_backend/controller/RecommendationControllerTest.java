package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.dto.RecommendationResponseDto;
import com.genie.hotel_genie_backend.dto.RoomDto;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.exception.AiServiceUnavailableException;
import com.genie.hotel_genie_backend.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecommendationController.class)
class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RecommendationService recommendationService;

    @Test
    void getRecommendations_Success() throws Exception {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;
        String preferences = "sea view, balcony";

        Room room = new Room("101", 1, 2, true, 10000L, "Standard", true, true, true, true, false, "TV, AC", 4.0, "Couple");
        RoomDto roomDto = new RoomDto();
        roomDto.setRoom(room);
        roomDto.setPrice(100.0);

        RecommendationResponseDto mockResponse = new RecommendationResponseDto(
                "Here are some recommendations.",
                List.of(roomDto),
                true,
                "OpenAI"
        );

        when(recommendationService.recommendRooms(any(LocalDate.class), any(LocalDate.class), anyInt(), anyString()))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/recommendations")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .param("preferences", preferences)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Here are some recommendations."))
                .andExpect(jsonPath("$.rooms[0].room.roomNr").value("101"))
                .andExpect(jsonPath("$.aiGenerated").value(true))
                .andExpect(jsonPath("$.provider").value("OpenAI"));
    }

    @Test
    void getRecommendations_NoRoomsAvailable() throws Exception {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;
        String preferences = "sea view, balcony";

        RecommendationResponseDto mockResponse = new RecommendationResponseDto(
                "No rooms available for the selected dates and occupancy.",
                Collections.emptyList(),
                false,
                "None"
        );

        when(recommendationService.recommendRooms(any(LocalDate.class), any(LocalDate.class), anyInt(), anyString()))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/recommendations")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .param("preferences", preferences)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No rooms available for the selected dates and occupancy."))
                .andExpect(jsonPath("$.rooms.length()").value(0))
                .andExpect(jsonPath("$.aiGenerated").value(false));
    }

    @Test
    void getRecommendations_AiServiceUnavailable() throws Exception {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;
        String preferences = "sea view, balcony";

        when(recommendationService.recommendRooms(any(LocalDate.class), any(LocalDate.class), anyInt(), anyString()))
                .thenThrow(new AiServiceUnavailableException("AI service is currently unavailable."));

        mockMvc.perform(get("/api/recommendations")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .param("preferences", preferences)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("AI service is currently unavailable."));
    }

    @Test
    void getRecommendations_InvalidInput() throws Exception {
        // Missing startDate
        mockMvc.perform(get("/api/recommendations")
                        .param("endDate", "2023-01-05")
                        .param("minOccupancy", "2")
                        .param("preferences", "test")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // Invalid minOccupancy
        mockMvc.perform(get("/api/recommendations")
                        .param("startDate", "2023-01-01")
                        .param("endDate", "2023-01-05")
                        .param("minOccupancy", "0") // Assuming service validates > 0
                        .param("preferences", "test")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()); // IllegalArgumentException from service
    }
}
