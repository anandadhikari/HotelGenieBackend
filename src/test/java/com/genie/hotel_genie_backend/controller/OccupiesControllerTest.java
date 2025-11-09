package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.dto.OccupiesDto;
import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.Occupies;
import com.genie.hotel_genie_backend.entity.OccupiesId;
import com.genie.hotel_genie_backend.mapper.OccupiesMapper;
import com.genie.hotel_genie_backend.service.OccupiesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OccupiesController.class)
class OccupiesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OccupiesService occupiesService;

    @MockBean
    private OccupiesMapper occupiesMapper;

    private final String CLIENT_EMAIL = "client@example.com";
    private final LocalDate BOOKING_START_DATE = LocalDate.of(2023, 1, 1);
    private final String BOOKING_ROOM_NR = "101";

    private Occupies createOccupiesEntity() {
        OccupiesId id = new OccupiesId(CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR);
        Occupies occupies = new Occupies();
        occupies.setId(id);
        occupies.setClient(new Client()); // Mock client if needed
        occupies.setBooking(new Booking()); // Mock booking if needed
        return occupies;
    }

    private OccupiesDto createOccupiesDto() {
        return new OccupiesDto(CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllOccupies_Success() throws Exception {
        List<Occupies> occupiesList = Arrays.asList(createOccupiesEntity(), createOccupiesEntity());
        List<OccupiesDto> occupiesDtoList = Arrays.asList(createOccupiesDto(), createOccupiesDto());

        when(occupiesService.getAllOccupies()).thenReturn(occupiesList);
        when(occupiesMapper.toDTO(any(Occupies.class))).thenReturn(createOccupiesDto());

        mockMvc.perform(get("/api/occupies")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clientEmail").value(CLIENT_EMAIL));

        verify(occupiesService, times(1)).getAllOccupies();
        verify(occupiesMapper, times(2)).toDTO(any(Occupies.class));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void getAllOccupies_AccessDenied() throws Exception {
        mockMvc.perform(get("/api/occupies")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(occupiesService, never()).getAllOccupies();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getOccupiesById_Found() throws Exception {
        Occupies occupies = createOccupiesEntity();
        OccupiesDto occupiesDto = createOccupiesDto();

        when(occupiesService.getOccupiesById(any(OccupiesId.class))).thenReturn(Optional.of(occupies));
        when(occupiesMapper.toDTO(any(Occupies.class))).thenReturn(occupiesDto);

        mockMvc.perform(get("/api/occupies/{clientEmail}/{startDate}/{roomNr}", CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientEmail").value(CLIENT_EMAIL));

        verify(occupiesService, times(1)).getOccupiesById(any(OccupiesId.class));
        verify(occupiesMapper, times(1)).toDTO(any(Occupies.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getOccupiesById_NotFound() throws Exception {
        when(occupiesService.getOccupiesById(any(OccupiesId.class))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/occupies/{clientEmail}/{startDate}/{roomNr}", CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(occupiesService, times(1)).getOccupiesById(any(OccupiesId.class));
        verify(occupiesMapper, never()).toDTO(any(Occupies.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createOccupies_Success() throws Exception {
        OccupiesDto occupiesDto = createOccupiesDto();
        Client client = new Client();
        Booking booking = new Booking();
        Occupies occupies = createOccupiesEntity();

        when(occupiesService.getClientByEmail(CLIENT_EMAIL)).thenReturn(client);
        when(occupiesService.getBookingByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR)).thenReturn(booking);
        when(occupiesMapper.toEntity(eq(occupiesDto), eq(client), eq(booking))).thenReturn(occupies);
        when(occupiesService.createOccupies(any(Occupies.class))).thenReturn(occupies);
        when(occupiesMapper.toDTO(any(Occupies.class))).thenReturn(occupiesDto);

        mockMvc.perform(post("/api/occupies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(occupiesDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientEmail").value(CLIENT_EMAIL));

        verify(occupiesService, times(1)).getClientByEmail(CLIENT_EMAIL);
        verify(occupiesService, times(1)).getBookingByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR);
        verify(occupiesMapper, times(1)).toEntity(eq(occupiesDto), eq(client), eq(booking));
        verify(occupiesService, times(1)).createOccupies(any(Occupies.class));
        verify(occupiesMapper, times(1)).toDTO(any(Occupies.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteOccupies_Success() throws Exception {
        when(occupiesService.deleteOccupies(any(OccupiesId.class))).thenReturn(true);

        mockMvc.perform(delete("/api/occupies/{clientEmail}/{startDate}/{roomNr}", CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(occupiesService, times(1)).deleteOccupies(any(OccupiesId.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteOccupies_NotFound() throws Exception {
        when(occupiesService.deleteOccupies(any(OccupiesId.class))).thenReturn(false);

        mockMvc.perform(delete("/api/occupies/{clientEmail}/{startDate}/{roomNr}", CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(occupiesService, times(1)).deleteOccupies(any(OccupiesId.class));
    }
}
