package com.genie.hotel_genie_backend.booking.service;

import com.genie.hotel_genie_backend.room.model.Room;
import com.genie.hotel_genie_backend.room.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class PricingServiceImpl implements PricingService {

    @Autowired
    private RoomRepository roomRepository;

    public Long calculatePrice(String roomNr, LocalDate startDate, LocalDate endDate) {
        return roomRepository.findByRoomNr(roomNr)
                .map(room -> {
                    // Ensure room and basePrice are not null before calculation
                    if (room == null) {
                        throw new IllegalArgumentException("Room object cannot be null for price calculation.");
                    }
                    Long basePrice = room.getBasePrice();
                    if (basePrice == null) {
                        throw new IllegalStateException("Room basePrice cannot be null for price calculation, even though schema defines it as non-nullable. Check database integrity.");
                    }
                    long numberOfDays = endDate.toEpochDay() - startDate.toEpochDay();
                    if (numberOfDays <= 0) {
                        throw new IllegalArgumentException("End date must be after start date for price calculation.");
                    }
                    return basePrice * numberOfDays;
                })
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    public Long calculatePrice(Room room, LocalDate startDate, LocalDate endDate) {
        // Ensure room and basePrice are not null before calculation
        if (room == null) {
            throw new IllegalArgumentException("Room object cannot be null for price calculation.");
        }
        Long basePrice = room.getBasePrice();
        if (basePrice == null) {
            throw new IllegalStateException("Room basePrice cannot be null for price calculation, even though schema defines it as non-nullable. Check database integrity.");
        }
        long numberOfDays = endDate.toEpochDay() - startDate.toEpochDay();
        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("End date must be after start date for price calculation.");
        }
        return basePrice * numberOfDays;
    }
}
