package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.dto.BookingDto;
import com.genie.hotel_genie_backend.entity.*;
import com.genie.hotel_genie_backend.entity.*;
import com.genie.hotel_genie_backend.repository.BookingRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import com.genie.hotel_genie_backend.repository.OccupiesRepository;
import com.genie.hotel_genie_backend.repository.RoomRepository;
import com.genie.hotel_genie_backend.utils.AuthUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OccupiesRepository occupiesRepository;

    @Mock
    private PricingService pricingService;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private BookingService bookingService;

    private Booking booking1;
    private Booking booking2;
    private Client client;
    private Room room;

    private final String CLIENT_EMAIL = "client@example.com";
    private final String ROOM_NR = "101";
    private final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    private final LocalDate END_DATE = LocalDate.of(2023, 1, 5);
    private final BookingId BOOKING_ID = new BookingId(START_DATE, ROOM_NR);

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setName("Test Client");

        room = new Room();
        room.setRoomNr(ROOM_NR);
        room.setBasePrice(10000L);

        booking1 = new Booking();
        booking1.setId(BOOKING_ID);
        booking1.setPrice(40000L);
        booking1.setEndDate(END_DATE);
        booking1.setClient(client);
        booking1.setRoom(room);
        booking1.setPaymentStatus(PaymentStatus.PENDING);

        booking2 = new Booking();
        booking2.setId(new BookingId(LocalDate.of(2023, 2, 1), "102"));
        booking2.setPrice(50000L);
        booking2.setEndDate(LocalDate.of(2023, 2, 5));
        booking2.setClient(client);
        booking2.setRoom(new Room());
        booking2.setPaymentStatus(PaymentStatus.COMPLETED);
    }

    @Test
    void getAllBookings_ReturnsListOfBookingDtos() {
        when(bookingRepository.findAll()).thenReturn(Arrays.asList(booking1, booking2));

        List<BookingDto> result = bookingService.getAllBookings();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(CLIENT_EMAIL, result.get(0).getClientEmail());
        assertEquals(ROOM_NR, result.get(0).getRoomNr());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    void getBookingById_Found_ReturnsBooking() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking1));

        Optional<Booking> result = bookingService.getBookingById(BOOKING_ID);

        assertTrue(result.isPresent());
        assertEquals(BOOKING_ID, result.get().getId());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
    }

    @Test
    void getBookingById_NotFound_ReturnsEmptyOptional() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.empty());

        Optional<Booking> result = bookingService.getBookingById(BOOKING_ID);

        assertFalse(result.isPresent());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
    }

    @Test
    void findByClientEmail_ReturnsListOfBookings() {
        when(bookingRepository.findByClientEmail(CLIENT_EMAIL)).thenReturn(Arrays.asList(booking1, booking2));

        List<Booking> result = bookingService.findByClientEmail(CLIENT_EMAIL);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(CLIENT_EMAIL, result.get(0).getClient().getEmail());
        verify(bookingRepository, times(1)).findByClientEmail(CLIENT_EMAIL);
    }

    @Test
    void createBooking_Success() {
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(roomRepository.findById(ROOM_NR)).thenReturn(Optional.of(room));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking1);
        when(occupiesRepository.save(any(Occupies.class))).thenReturn(new Occupies());

        Booking result = bookingService.createBooking(booking1, CLIENT_EMAIL, ROOM_NR);

        assertNotNull(result);
        assertEquals(BOOKING_ID, result.getId());
        assertEquals(client, result.getClient());
        assertEquals(room, result.getRoom());
        verify(clientRepository, times(1)).findByEmail(CLIENT_EMAIL);
        verify(roomRepository, times(1)).findById(ROOM_NR);
        verify(bookingRepository, times(1)).save(booking1);
        verify(occupiesRepository, times(1)).save(any(Occupies.class));
    }

    @Test
    void createBooking_ClientNotFound_ThrowsException() {
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(booking1, CLIENT_EMAIL, ROOM_NR);
        });

        assertEquals("Client not found for email: " + CLIENT_EMAIL, exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(CLIENT_EMAIL);
        verify(roomRepository, never()).findById(anyString());
        verify(bookingRepository, never()).save(any(Booking.class));
        verify(occupiesRepository, never()).save(any(Occupies.class));
    }

    @Test
    void createBooking_RoomNotFound_ThrowsException() {
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(roomRepository.findById(ROOM_NR)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            bookingService.createBooking(booking1, CLIENT_EMAIL, ROOM_NR);
        });

        assertEquals("Room not found with number: " + ROOM_NR, exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(CLIENT_EMAIL);
        verify(roomRepository, times(1)).findById(ROOM_NR);
        verify(bookingRepository, never()).save(any(Booking.class));
        verify(occupiesRepository, never()).save(any(Occupies.class));
    }

    @Test
    void createBookingAdmin_Success() {
        BookingDto bookingDto = new BookingDto(null, START_DATE, END_DATE, ROOM_NR, CLIENT_EMAIL, null);
        when(roomRepository.findById(ROOM_NR)).thenReturn(Optional.of(room));
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(pricingService.calculatePrice(ROOM_NR, START_DATE, END_DATE)).thenReturn(40000L);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking1);

        Booking result = bookingService.createBookingAdmin(bookingDto);

        assertNotNull(result);
        assertEquals(BOOKING_ID, result.getId());
        assertEquals(40000L, result.getPrice());
        verify(roomRepository, times(1)).findById(ROOM_NR);
        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
        verify(pricingService, times(1)).calculatePrice(ROOM_NR, START_DATE, END_DATE);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void updateBooking_Success() {
        BookingDto bookingDto = new BookingDto(null, START_DATE, LocalDate.of(2023, 1, 6), ROOM_NR, CLIENT_EMAIL, null);
        Booking updatedBooking = new Booking();
        updatedBooking.setId(BOOKING_ID);
        updatedBooking.setEndDate(LocalDate.of(2023, 1, 6));
        updatedBooking.setPrice(50000L); // New price

        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking1));
        when(pricingService.calculatePrice(ROOM_NR, START_DATE, LocalDate.of(2023, 1, 6))).thenReturn(50000L);
        when(bookingRepository.save(any(Booking.class))).thenReturn(updatedBooking);

        Booking result = bookingService.updateBooking(bookingDto);

        assertNotNull(result);
        assertEquals(LocalDate.of(2023, 1, 6), result.getEndDate());
        assertEquals(50000L, result.getPrice());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
        verify(pricingService, times(1)).calculatePrice(ROOM_NR, START_DATE, LocalDate.of(2023, 1, 6));
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void deleteBookingAdmin_Success() {
        when(bookingRepository.existsById(BOOKING_ID)).thenReturn(true);
        doNothing().when(bookingRepository).deleteById(BOOKING_ID);

        boolean result = bookingService.deleteBookingAdmin(BOOKING_ID);

        assertTrue(result);
        verify(bookingRepository, times(1)).existsById(BOOKING_ID);
        verify(bookingRepository, times(1)).deleteById(BOOKING_ID);
    }

    @Test
    void deleteBookingAdmin_NotFound_ReturnsFalse() {
        when(bookingRepository.existsById(BOOKING_ID)).thenReturn(false);

        boolean result = bookingService.deleteBookingAdmin(BOOKING_ID);

        assertFalse(result);
        verify(bookingRepository, times(1)).existsById(BOOKING_ID);
        verify(bookingRepository, never()).deleteById(any(BookingId.class));
    }

    @Test
    void updateBookingStatus_Success() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking1));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking1);

        bookingService.updateBookingStatus(ROOM_NR, START_DATE, CLIENT_EMAIL, "COMPLETED");

        assertEquals(PaymentStatus.COMPLETED, booking1.getPaymentStatus());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
        verify(bookingRepository, times(1)).save(booking1);
    }

    @Test
    void updateBookingStatus_BookingNotFound_ThrowsException() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            bookingService.updateBookingStatus(ROOM_NR, START_DATE, CLIENT_EMAIL, "COMPLETED");
        });

        assertEquals("Booking not found for room " + ROOM_NR + " starting " + START_DATE, exception.getMessage());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void updateBookingStatus_ClientEmailMismatch_ThrowsException() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking1));

        SecurityException exception = assertThrows(SecurityException.class, () -> {
            bookingService.updateBookingStatus(ROOM_NR, START_DATE, "wrong@example.com", "COMPLETED");
        });

        assertEquals("Client email does not match booking record", exception.getMessage());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void updateBookingStatus_InvalidStatus_ThrowsException() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking1));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.updateBookingStatus(ROOM_NR, START_DATE, CLIENT_EMAIL, "INVALID_STATUS");
        });

        assertEquals("Invalid payment status: INVALID_STATUS", exception.getMessage());
        verify(bookingRepository, times(1)).findById(BOOKING_ID);
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
