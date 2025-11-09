package com.genie.hotel_genie_backend.booking.mapper;


import com.genie.hotel_genie_backend.booking.dto.OccupiesDto;
import com.genie.hotel_genie_backend.booking.model.Booking;
import com.genie.hotel_genie_backend.user.model.Client;
import com.genie.hotel_genie_backend.booking.model.Occupies;
import com.genie.hotel_genie_backend.booking.model.OccupiesId;
import org.springframework.stereotype.Component;

@Component
public class OccupiesMapper {

    public OccupiesDto toDTO(Occupies occupies) {
        return new OccupiesDto(
                occupies.getId().getClientEmail(),
                occupies.getId().getBookingStartDate(),
                occupies.getId().getBookingRoomNr()
        );
    }

    public Occupies toEntity(OccupiesDto OccupiesDto, Client client, Booking booking) {
        OccupiesId occupiesId = new OccupiesId(
                OccupiesDto.getClientEmail(),
                OccupiesDto.getBookingStartDate(),
                OccupiesDto.getBookingRoomNr()
        );

        Occupies occupies = new Occupies();
        occupies.setId(occupiesId);
        occupies.setClient(client);
        occupies.setBooking(booking);

        return occupies;
    }
}