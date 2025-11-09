package com.genie.hotel_genie_backend.booking.service;

import com.genie.hotel_genie_backend.booking.dto.BookingDto;
import com.genie.hotel_genie_backend.booking.model.Booking;
import com.genie.hotel_genie_backend.booking.model.BookingId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    List<BookingDto> getAllBookings();
    Optional<Booking> getBookingById(BookingId bookingId);
    List<Booking> findByClientEmail(String email);
    Booking createBooking(Booking booking, String clientEmail, String roomNr);
    Booking createBookingAdmin(BookingDto bookingDto);
    Booking updateBooking(BookingDto bookingDto);
    boolean deleteBooking(BookingId bookingId);
    boolean deleteBookingAdmin(BookingId bookingId);
    void updateBookingStatus(String roomNr, LocalDate startDate, String clientEmail, String status);
}