package com.genie.hotel_genie_backend.booking.service;

import com.genie.hotel_genie_backend.booking.model.Booking;
import com.genie.hotel_genie_backend.user.model.Client;
import com.genie.hotel_genie_backend.booking.model.Occupies;
import com.genie.hotel_genie_backend.booking.model.OccupiesId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OccupiesService {
    List<Occupies> getAllOccupies();
    Optional<Occupies> getOccupiesById(OccupiesId occupiesId);
    Occupies createOccupies(Occupies occupies);
    boolean deleteOccupies(OccupiesId occupiesId);
    Client getClientByEmail(String email);
    Booking getBookingByStartDateAndRoomNr(LocalDate startDate, String roomNr);
}