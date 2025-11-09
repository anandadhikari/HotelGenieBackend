package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.BookingId;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.Occupies;
import com.genie.hotel_genie_backend.entity.OccupiesId;
import com.genie.hotel_genie_backend.exception.ResourceNotFoundException;
import com.genie.hotel_genie_backend.repository.BookingRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import com.genie.hotel_genie_backend.repository.OccupiesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OccupiesServiceTest {

    @Mock
    private OccupiesRepository occupiesRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private OccupiesService occupiesService;

    private Occupies occupies1;
    private OccupiesId occupiesId1;
    private Client client;
    private Booking booking;

    private final String CLIENT_EMAIL = "client@example.com";
    private final LocalDate BOOKING_START_DATE = LocalDate.of(2023, 1, 1);
    private final String BOOKING_ROOM_NR = "101";

    @BeforeEach
    void setUp() {
        occupiesId1 = new OccupiesId(CLIENT_EMAIL, BOOKING_START_DATE, BOOKING_ROOM_NR);

        client = new Client();
        client.setEmail(CLIENT_EMAIL);

        booking = new Booking();
        booking.setId(new BookingId(BOOKING_START_DATE, BOOKING_ROOM_NR));

        occupies1 = new Occupies(occupiesId1, client, booking);
    }

    @Test
    void getAllOccupies_ReturnsListOfOccupies() {
        when(occupiesRepository.findAll()).thenReturn(Arrays.asList(occupies1));

        List<Occupies> result = occupiesService.getAllOccupies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(occupiesId1, result.get(0).getId());
        verify(occupiesRepository, times(1)).findAll();
    }

    @Test
    void getOccupiesById_Found_ReturnsOccupies() {
        when(occupiesRepository.findById(occupiesId1)).thenReturn(Optional.of(occupies1));

        Optional<Occupies> result = occupiesService.getOccupiesById(occupiesId1);

        assertTrue(result.isPresent());
        assertEquals(occupiesId1, result.get().getId());
        verify(occupiesRepository, times(1)).findById(occupiesId1);
    }

    @Test
    void getOccupiesById_NotFound_ReturnsEmptyOptional() {
        when(occupiesRepository.findById(occupiesId1)).thenReturn(Optional.empty());

        Optional<Occupies> result = occupiesService.getOccupiesById(occupiesId1);

        assertFalse(result.isPresent());
        verify(occupiesRepository, times(1)).findById(occupiesId1);
    }

    @Test
    void createOccupies_ReturnsSavedOccupies() {
        when(occupiesRepository.save(any(Occupies.class))).thenReturn(occupies1);

        Occupies result = occupiesService.createOccupies(occupies1);

        assertNotNull(result);
        assertEquals(occupiesId1, result.getId());
        verify(occupiesRepository, times(1)).save(occupies1);
    }

    @Test
    void deleteOccupies_Found_ReturnsTrue() {
        when(occupiesRepository.findById(occupiesId1)).thenReturn(Optional.of(occupies1));
        doNothing().when(occupiesRepository).delete(occupies1);

        boolean result = occupiesService.deleteOccupies(occupiesId1);

        assertTrue(result);
        verify(occupiesRepository, times(1)).findById(occupiesId1);
        verify(occupiesRepository, times(1)).delete(occupies1);
    }

    @Test
    void deleteOccupies_NotFound_ReturnsFalse() {
        when(occupiesRepository.findById(occupiesId1)).thenReturn(Optional.empty());

        boolean result = occupiesService.deleteOccupies(occupiesId1);

        assertFalse(result);
        verify(occupiesRepository, times(1)).findById(occupiesId1);
        verify(occupiesRepository, never()).delete(any(Occupies.class));
    }

    @Test
    void getClientByEmail_Found_ReturnsClient() {
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        Client result = occupiesService.getClientByEmail(CLIENT_EMAIL);

        assertNotNull(result);
        assertEquals(CLIENT_EMAIL, result.getEmail());
        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
    }

    @Test
    void getClientByEmail_NotFound_ThrowsResourceNotFoundException() {
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            occupiesService.getClientByEmail(CLIENT_EMAIL);
        });

        assertEquals("Client not found with email: " + CLIENT_EMAIL, exception.getMessage());
        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
    }

    @Test
    void getBookingByStartDateAndRoomNr_Found_ReturnsBooking() {
        when(bookingRepository.findByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR)).thenReturn(Optional.of(booking));

        Booking result = occupiesService.getBookingByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR);

        assertNotNull(result);
        assertEquals(BOOKING_START_DATE, result.getId().getStartDate());
        assertEquals(BOOKING_ROOM_NR, result.getId().getRoomNr());
        verify(bookingRepository, times(1)).findByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR);
    }

    @Test
    void getBookingByStartDateAndRoomNr_NotFound_ThrowsResourceNotFoundException() {
        when(bookingRepository.findByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            occupiesService.getBookingByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR);
        });

        assertEquals("Booking not found with start date: " + BOOKING_START_DATE + " and room number: " + BOOKING_ROOM_NR, exception.getMessage());
        verify(bookingRepository, times(1)).findByStartDateAndRoomNr(BOOKING_START_DATE, BOOKING_ROOM_NR);
    }
}
