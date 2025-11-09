package com.genie.hotel_genie_backend.room.dto;

import com.genie.hotel_genie_backend.room.model.Room;
import lombok.Data;

@Data
public class RoomDto {
    private Room room;
    private Double price;
}