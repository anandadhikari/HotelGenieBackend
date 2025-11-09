package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.config.JwtAuthenticationFilter;
import com.genie.hotel_genie_backend.dto.RoomDto;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.service.RoomService;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils; // Updated import
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MainController.class)
@Import({JwtUtils.class, JwtAuthenticationFilter.class})
class MainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoomService roomService;

    @Test
    void availableRooms_Success() throws Exception {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        Room room1 = new Room("101", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        Room room2 = new Room("102", 1, 3, true, 15000L, "Deluxe", true, true, true, true, false, "TV, AC, Balcony", 4.5, "Family");

        RoomDto roomDto1 = new RoomDto();
        roomDto1.setRoom(room1);
        roomDto1.setPrice(100.0);

        RoomDto roomDto2 = new RoomDto();
        roomDto2.setRoom(room2);
        roomDto2.setPrice(150.0);

        List<RoomDto> availableRooms = Arrays.asList(roomDto1, roomDto2);

        when(roomService.availableRooms(any(LocalDate.class), any(LocalDate.class), anyInt()))
                .thenReturn(availableRooms);

        mockMvc.perform(get("/api/main/available-rooms")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].room.roomNr").value("101"))
                .andExpect(jsonPath("$[0].price").value(100.0))
                .andExpect(jsonPath("$[1].room.roomNr").value("102"))
                .andExpect(jsonPath("$[1].price").value(150.0));
    }

    @Test
    void availableRooms_NoRoomsFound() throws Exception {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        when(roomService.availableRooms(any(LocalDate.class), any(LocalDate.class), anyInt()))
                .thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/main/available-rooms")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("minOccupancy", String.valueOf(minOccupancy))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void availableRooms_InvalidInput() throws Exception {
        // Missing startDate parameter
        mockMvc.perform(get("/api/main/available-rooms")
                        .param("endDate", "2023-01-05")
                        .param("minOccupancy", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // Invalid minOccupancy parameter
        mockMvc.perform(get("/api/main/available-rooms")
                        .param("startDate", "2023-01-01")
                        .param("endDate", "2023-01-05")
                        .param("minOccupancy", "abc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
