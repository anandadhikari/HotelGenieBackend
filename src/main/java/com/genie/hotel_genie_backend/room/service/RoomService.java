package com.genie.hotel_genie_backend.room.service;

import com.genie.hotel_genie_backend.room.dto.RoomDto;
import com.genie.hotel_genie_backend.room.dto.RoomResponseDto;
import com.genie.hotel_genie_backend.room.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomService {
    List<RoomResponseDto> getAllRooms();
    Optional<Room> getRoomByRoomNr(String roomNr);
    Room createRoom(Room room);
    Optional<Room> updateRoom(String roomNr, Room updatedRoom);
    boolean deleteRoom(String roomNr);
    List<RoomDto> availableRooms(LocalDate startDate, LocalDate endDate, int minOccupancy);
}