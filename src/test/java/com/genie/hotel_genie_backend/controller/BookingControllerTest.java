package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.config.JwtAuthenticationFilter;
import com.genie.hotel_genie_backend.dto.BookingDto;
import com.genie.hotel_genie_backend.dto.CheckoutRequest;
import com.genie.hotel_genie_backend.dto.CheckoutResponse;
import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.BookingId;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.PaymentStatus;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.service.BookingService;
import com.genie.hotel_genie_backend.service.PricingService;
import com.genie.hotel_genie_backend.service.StripeService;
import com.genie.hotel_genie_backend.utils.AuthUtils;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils; // Updated import
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@Import({JwtUtils.class, JwtAuthenticationFilter.class})
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private StripeService stripeService;

    @MockBean
    private PricingService pricingService;

    private final String TEST_CLIENT_EMAIL = "client@example.com";
    private final String TEST_ADMIN_EMAIL = "admin@example.com";
    private final LocalDate START_DATE = LocalDate.of(2023, 10, 26);
    private final LocalDate END_DATE = LocalDate.of(2023, 10, 28);
    private final String ROOM_NR = "101";

    private Booking createBooking(String clientEmail, String roomNr, LocalDate startDate, LocalDate endDate, PaymentStatus status) {
        Booking booking = new Booking();
        booking.setId(new BookingId(startDate, roomNr));
        booking.setEndDate(endDate);
        booking.setPrice(20000L);
        booking.setPaymentStatus(status);
        Client client = new Client();
        client.setEmail(clientEmail);
        booking.setClient(client);
        Room room = new Room();
        room.setRoomNr(roomNr);
        booking.setRoom(room);
        return booking;
    }

    private BookingDto createBookingDto(String clientEmail, String roomNr, LocalDate startDate, LocalDate endDate) {
        return new BookingDto(20000L, startDate, endDate, roomNr, clientEmail, null);
    }

    @BeforeEach
    void setUp() {
        // Mock AuthUtils.getAuthenticatedEmail() for each test
        // This needs to be done carefully as MockedStatic is per-thread and per-test
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void getAllBookings_Admin_Success() throws Exception {
        Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
        when(bookingService.getAllBookings()).thenReturn(Arrays.asList(objectMapper.convertValue(booking, BookingDto.class)));

        mockMvc.perform(get("/api/bookings/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clientEmail").value(TEST_CLIENT_EMAIL));

        verify(bookingService, times(1)).getAllBookings();
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void getAllBookings_Client_Forbidden() throws Exception {
        mockMvc.perform(get("/api/bookings/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(bookingService, never()).getAllBookings();
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void getBooking_Admin_Found() throws Exception {
        Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
        when(bookingService.getBookingById(any(BookingId.class))).thenReturn(Optional.of(booking));

        mockMvc.perform(get("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id.startDate").value(START_DATE.toString()))
                .andExpect(jsonPath("$.id.roomNr").value(ROOM_NR));

        verify(bookingService, times(1)).getBookingById(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void getBooking_Admin_NotFound() throws Exception {
        when(bookingService.getBookingById(any(BookingId.class))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(bookingService, times(1)).getBookingById(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void getBooking_Client_Forbidden() throws Exception {
        mockMvc.perform(get("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(bookingService, never()).getBookingById(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void getClientBookings_Success() throws Exception {
        try (MockedStatic<AuthUtils> mockedAuthUtils = mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn(TEST_CLIENT_EMAIL);

            Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
            when(bookingService.findByClientEmail(TEST_CLIENT_EMAIL)).thenReturn(Arrays.asList(booking));

            mockMvc.perform(get("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].clientEmail").value(TEST_CLIENT_EMAIL));

            verify(bookingService, times(1)).findByClientEmail(TEST_CLIENT_EMAIL);
        }
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void createBooking_Client_Success() throws Exception {
        try (MockedStatic<AuthUtils> mockedAuthUtils = mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn(TEST_CLIENT_EMAIL);

            Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
            CheckoutResponse checkoutResponse = new CheckoutResponse("SUCCESS", "Session created", "cs_test_123", "http://stripe.com/checkout");

            when(pricingService.calculatePrice(anyString(), any(LocalDate.class), any(LocalDate.class))).thenReturn(20000L);
            when(stripeService.createCheckoutSession(anyString(), any(LocalDate.class), any(LocalDate.class), any(CheckoutRequest.class))).thenReturn(checkoutResponse);
            when(bookingService.createBooking(any(Booking.class), anyString(), anyString())).thenReturn(booking);

            mockMvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(booking)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("SUCCESS"))
                    .andExpect(jsonPath("$.checkoutId").value("cs_test_123"));

            verify(pricingService, times(1)).calculatePrice(anyString(), any(LocalDate.class), any(LocalDate.class));
            verify(stripeService, times(1)).createCheckoutSession(anyString(), any(LocalDate.class), any(LocalDate.class), any(CheckoutRequest.class));
            verify(bookingService, times(1)).createBooking(any(Booking.class), eq(TEST_CLIENT_EMAIL), eq(ROOM_NR));
        }
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void createBooking_Admin_Forbidden() throws Exception {
        Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);

        mockMvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(booking)))
                    .andExpect(status().isForbidden());

        verify(bookingService, never()).createBooking(any(Booking.class), anyString(), anyString());
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void createBookingAdmin_Success() throws Exception {
        BookingDto bookingDto = createBookingDto(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE);
        Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
        when(bookingService.createBookingAdmin(any(BookingDto.class))).thenReturn(booking);

        mockMvc.perform(post("/api/bookings/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingDto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Booking successfully created with ID: " + booking.getId().hashCode()));

        verify(bookingService, times(1)).createBookingAdmin(any(BookingDto.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void createBookingAdmin_Client_Forbidden() throws Exception {
        BookingDto bookingDto = createBookingDto(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE);

        mockMvc.perform(post("/api/bookings/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingDto)))
                .andExpect(status().isForbidden());

        verify(bookingService, never()).createBookingAdmin(any(BookingDto.class));
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void updateBookingAdmin_Success() throws Exception {
        BookingDto bookingDto = createBookingDto(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE);
        Booking booking = createBooking(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE, PaymentStatus.PENDING);
        when(bookingService.updateBooking(any(BookingDto.class))).thenReturn(booking);

        mockMvc.perform(put("/api/bookings/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Booking successfully updated with ID: " + booking.getId().hashCode()));

        verify(bookingService, times(1)).updateBooking(any(BookingDto.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void updateBookingAdmin_Client_Forbidden() throws Exception {
        BookingDto bookingDto = createBookingDto(TEST_CLIENT_EMAIL, ROOM_NR, START_DATE, END_DATE);

        mockMvc.perform(put("/api/bookings/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingDto)))
                .andExpect(status().isForbidden());

        verify(bookingService, never()).updateBooking(any(BookingDto.class));
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void deleteBookingAdmin_Success() throws Exception {
        when(bookingService.deleteBookingAdmin(any(BookingId.class))).thenReturn(true);

        mockMvc.perform(delete("/api/bookings/admin/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(bookingService, times(1)).deleteBookingAdmin(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_ADMIN_EMAIL, roles = "ADMIN")
    void deleteBookingAdmin_NotFound() throws Exception {
        when(bookingService.deleteBookingAdmin(any(BookingId.class))).thenReturn(false);

        mockMvc.perform(delete("/api/bookings/admin/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(bookingService, times(1)).deleteBookingAdmin(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void deleteBookingAdmin_Client_Forbidden() throws Exception {
        mockMvc.perform(delete("/api/bookings/admin/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(bookingService, never()).deleteBookingAdmin(any(BookingId.class));
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void deleteBooking_Client_Success() throws Exception {
        try (MockedStatic<AuthUtils> mockedAuthUtils = mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn(TEST_CLIENT_EMAIL);

            when(bookingService.deleteBooking(any(BookingId.class))).thenReturn(true);

            mockMvc.perform(delete("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNoContent());

            verify(bookingService, times(1)).deleteBooking(any(BookingId.class));
        }
    }

    @Test
    @WithMockUser(username = TEST_CLIENT_EMAIL, roles = "CLIENT")
    void deleteBooking_Client_NotFound() throws Exception {
        try (MockedStatic<AuthUtils> mockedAuthUtils = mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn(TEST_CLIENT_EMAIL);

            when(bookingService.deleteBooking(any(BookingId.class))).thenReturn(false);

            mockMvc.perform(delete("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());

            verify(bookingService, times(1)).deleteBooking(any(BookingId.class));
        }
    }

    @Test
    @WithMockUser(username = "another_client@example.com", roles = "CLIENT")
    void deleteBooking_Client_AccessDenied() throws Exception {
        try (MockedStatic<AuthUtils> mockedAuthUtils = mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn("another_client@example.com");

            // Simulate that the booking service throws AccessDeniedException if a client tries to delete another's booking
            doThrow(new AccessDeniedException("You are not authorized to delete this booking."))
                    .when(bookingService).deleteBooking(any(BookingId.class));

            mockMvc.perform(delete("/api/bookings/{startDate}/{roomNr}", START_DATE, ROOM_NR)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden()); // AccessDeniedException typically maps to 403

            verify(bookingService, times(1)).deleteBooking(any(BookingId.class));
        }
        }
}
