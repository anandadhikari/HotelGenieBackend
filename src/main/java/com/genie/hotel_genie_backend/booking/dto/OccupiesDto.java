package com.genie.hotel_genie_backend.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OccupiesDto {

    private String clientEmail;
    private LocalDate bookingStartDate;
    private String bookingRoomNr;

}
