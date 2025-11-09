package com.genie.hotel_genie_backend.booking.service;

import com.genie.hotel_genie_backend.room.model.Room;

import java.time.LocalDate;

public interface PricingService {
    Long calculatePrice(String roomNr, LocalDate startDate, LocalDate endDate);
    Long calculatePrice(Room room, LocalDate startDate, LocalDate endDate);
}