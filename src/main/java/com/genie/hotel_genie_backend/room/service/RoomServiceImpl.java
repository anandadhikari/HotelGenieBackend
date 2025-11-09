package com.genie.hotel_genie_backend.room.service;

import com.genie.hotel_genie_backend.booking.service.PricingService;
import com.genie.hotel_genie_backend.room.dto.RoomDto;
import com.genie.hotel_genie_backend.room.dto.RoomResponseDto;
import com.genie.hotel_genie_backend.room.model.Room;
import com.genie.hotel_genie_backend.room.repository.RoomRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Transactional
@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private PricingService pricingService;

    public List<RoomResponseDto> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private RoomResponseDto mapToDto(Room room) {
        RoomResponseDto dto = new RoomResponseDto();
        dto.setRoomNr(room.getRoomNr());
        dto.setFloor(room.getFloor());
        dto.setMaxOccupancy(room.getMaxOccupancy());
        dto.setAvailable(room.isAvailable());
        dto.setBasePrice(room.getBasePrice());
        dto.setRoomType(room.getRoomType());
        dto.setHasSeaView(room.isHasSeaView());
        dto.setHasBalcony(room.isHasBalcony());
        dto.setHasWifi(room.isHasWifi());
        dto.setHasAirConditioning(room.isHasAirConditioning());
        dto.setPetFriendly(room.isPetFriendly());
        dto.setAmenities(room.getAmenities());
        dto.setRating(room.getRating());
        dto.setPreferredFor(room.getPreferredFor());
        return dto;
    }

    public Optional<Room> getRoomByRoomNr(String roomNr) {

        return roomRepository.findById(roomNr);
    }

    public Room createRoom(Room room) {

        return roomRepository.save(room);
    }

    public Optional<Room> updateRoom(String roomNr, Room updatedRoom) {
        return roomRepository.findById(roomNr).map(existingRoom -> {
            updatedRoom.setRoomNr(roomNr);
            return roomRepository.save(updatedRoom);
        });
    }

    public boolean deleteRoom(String roomNr) {
        return roomRepository.findById(roomNr).map(room -> {
            roomRepository.delete(room);
            return true;
        }).orElse(false);
    }

    @Override
    public List<RoomDto> availableRooms(LocalDate startDate, LocalDate endDate, int minOccupancy) {
        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);
        List<RoomDto> roomDTOs = new ArrayList<>();

        // Calculate price for each room based on dates
        for (Room room : availableRooms) {
            Long price = pricingService.calculatePrice(room, startDate, endDate);
            RoomDto roomDto = new RoomDto();
            roomDto.setRoom(room);
            roomDto.setPrice(Double.valueOf(price));
            roomDTOs.add(roomDto);
        }

        return roomDTOs;
    }
}