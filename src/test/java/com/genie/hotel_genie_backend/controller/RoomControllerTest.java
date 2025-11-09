package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.dto.RoomResponseDto;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoomService roomService;

    private Room createRoom(String roomNr) {
        return new Room(roomNr, 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
    }

    private RoomResponseDto createRoomResponseDto(String roomNr) {
        RoomResponseDto dto = new RoomResponseDto();
        dto.setRoomNr(roomNr);
        dto.setFloor(1);
        dto.setMaxOccupancy(2);
        dto.setAvailable(true);
        dto.setBasePrice(10000L);
        dto.setRoomType("Standard");
        dto.setHasSeaView(false);
        dto.setHasBalcony(false);
        dto.setHasWifi(true);
        dto.setHasAirConditioning(true);
        dto.setPetFriendly(false);
        dto.setAmenities("TV, AC");
        dto.setRating(4.0);
        dto.setPreferredFor("Couple");
        return dto;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllRooms_Success() throws Exception {
        List<RoomResponseDto> rooms = Arrays.asList(createRoomResponseDto("101"), createRoomResponseDto("102"));
        when(roomService.getAllRooms()).thenReturn(rooms);

        mockMvc.perform(get("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].roomNr").value("101"));

        verify(roomService, times(1)).getAllRooms();
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void getAllRooms_AccessDenied() throws Exception {
        mockMvc.perform(get("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden()); // Expect 403 Forbidden for non-ADMIN
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getRoomByRoomNr_Found() throws Exception {
        Room room = createRoom("101");
        when(roomService.getRoomByRoomNr("101")).thenReturn(Optional.of(room));

        mockMvc.perform(get("/api/rooms/{roomnr}", "101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomNr").value("101"));

        verify(roomService, times(1)).getRoomByRoomNr("101");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getRoomByRoomNr_NotFound() throws Exception {
        when(roomService.getRoomByRoomNr("999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/rooms/{roomnr}", "999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(roomService, times(1)).getRoomByRoomNr("999");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createRoom_Success() throws Exception {
        Room room = createRoom("103");
        when(roomService.createRoom(any(Room.class))).thenReturn(room);

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNr").value("103"));

        verify(roomService, times(1)).createRoom(any(Room.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateRoom_Success() throws Exception {
        Room updatedRoom = createRoom("101");
        updatedRoom.setBasePrice(12000L);
        when(roomService.updateRoom(anyString(), any(Room.class))).thenReturn(Optional.of(updatedRoom));

        mockMvc.perform(put("/api/rooms/{roomnr}", "101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRoom)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basePrice").value(12000L));

        verify(roomService, times(1)).updateRoom(anyString(), any(Room.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateRoom_NotFound() throws Exception {
        Room updatedRoom = createRoom("999");
        when(roomService.updateRoom(anyString(), any(Room.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/rooms/{roomnr}", "999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRoom)))
                .andExpect(status().isNotFound());

        verify(roomService, times(1)).updateRoom(anyString(), any(Room.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteRoom_Success() throws Exception {
        when(roomService.deleteRoom("101")).thenReturn(true);

        mockMvc.perform(delete("/api/rooms/{roomnr}", "101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Room deleted successfully"));

        verify(roomService, times(1)).deleteRoom("101");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteRoom_NotFound() throws Exception {
        when(roomService.deleteRoom("999")).thenReturn(false);

        mockMvc.perform(delete("/api/rooms/{roomnr}", "999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Room not found"));

        verify(roomService, times(1)).deleteRoom("999");
    }
}
