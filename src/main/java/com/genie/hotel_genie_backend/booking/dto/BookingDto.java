package com.genie.hotel_genie_backend.booking.dto;

import com.genie.hotel_genie_backend.room.model.Room;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    private Long price;
    private LocalDate startDate;
    private LocalDate endDate;
    private String roomNr;
    private String clientEmail;
    private Room room;
}
