package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.dto.RoomDto;
import com.genie.hotel_genie_backend.dto.RoomResponseDto;
import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private RoomService roomService;

    private Room room1;
    private Room room2;

    @BeforeEach
    void setUp() {
        room1 = new Room("101", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        room2 = new Room("102", 1, 3, true, 15000L, "Deluxe", true, true, true, true, false, "TV, AC, Balcony", 4.5, "Family");
    }

    @Test
    void getAllRooms_ReturnsListOfRoomResponseDtos() {
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2));

        List<RoomResponseDto> result = roomService.getAllRooms();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("101", result.get(0).getRoomNr());
        assertEquals("102", result.get(1).getRoomNr());
        verify(roomRepository, times(1)).findAll();
    }

    @Test
    void getRoomByRoomNr_Found_ReturnsRoom() {
        when(roomRepository.findById("101")).thenReturn(Optional.of(room1));

        Optional<Room> result = roomService.getRoomByRoomNr("101");

        assertTrue(result.isPresent());
        assertEquals("101", result.get().getRoomNr());
        verify(roomRepository, times(1)).findById("101");
    }

    @Test
    void getRoomByRoomNr_NotFound_ReturnsEmptyOptional() {
        when(roomRepository.findById("999")).thenReturn(Optional.empty());

        Optional<Room> result = roomService.getRoomByRoomNr("999");

        assertFalse(result.isPresent());
        verify(roomRepository, times(1)).findById("999");
    }

    @Test
    void createRoom_ReturnsSavedRoom() {
        when(roomRepository.save(any(Room.class))).thenReturn(room1);

        Room result = roomService.createRoom(room1);

        assertNotNull(result);
        assertEquals("101", result.getRoomNr());
        verify(roomRepository, times(1)).save(room1);
    }

    @Test
    void updateRoom_Found_ReturnsUpdatedRoom() {
        Room updatedDetails = new Room("101", 2, 3, false, 12000L, "Suite", true, true, true, true, true, "All", 5.0, "Luxury");
        when(roomRepository.findById("101")).thenReturn(Optional.of(room1));
        when(roomRepository.save(any(Room.class))).thenReturn(updatedDetails);

        Optional<Room> result = roomService.updateRoom("101", updatedDetails);

        assertTrue(result.isPresent());
        assertEquals("101", result.get().getRoomNr());
        assertEquals(2, result.get().getFloor());
        assertEquals(12000L, result.get().getBasePrice());
        verify(roomRepository, times(1)).findById("101");
        verify(roomRepository, times(1)).save(any(Room.class));
    }

    @Test
    void updateRoom_NotFound_ReturnsEmptyOptional() {
        Room updatedDetails = new Room("999", 2, 3, false, 12000L, "Suite", true, true, true, true, true, "All", 5.0, "Luxury");
        when(roomRepository.findById("999")).thenReturn(Optional.empty());

        Optional<Room> result = roomService.updateRoom("999", updatedDetails);

        assertFalse(result.isPresent());
        verify(roomRepository, times(1)).findById("999");
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void deleteRoom_Found_ReturnsTrue() {
        when(roomRepository.findById("101")).thenReturn(Optional.of(room1));
        doNothing().when(roomRepository).delete(room1);

        boolean result = roomService.deleteRoom("101");

        assertTrue(result);
        verify(roomRepository, times(1)).findById("101");
        verify(roomRepository, times(1)).delete(room1);
    }

    @Test
    void deleteRoom_NotFound_ReturnsFalse() {
        when(roomRepository.findById("999")).thenReturn(Optional.empty());

        boolean result = roomService.deleteRoom("999");

        assertFalse(result);
        verify(roomRepository, times(1)).findById("999");
        verify(roomRepository, never()).delete(any(Room.class));
    }

    @Test
    void availableRooms_ReturnsListOfRoomDtosWithPrices() {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;
        Long calculatedPrice1 = 40000L; // 10000 * 4 days
        Long calculatedPrice2 = 60000L; // 15000 * 4 days

        when(roomRepository.findAvailableRooms(startDate, endDate, minOccupancy)).thenReturn(Arrays.asList(room1, room2));
        when(pricingService.calculatePrice(room1, startDate, endDate)).thenReturn(calculatedPrice1);
        when(pricingService.calculatePrice(room2, startDate, endDate)).thenReturn(calculatedPrice2);

        List<RoomDto> result = roomService.availableRooms(startDate, endDate, minOccupancy);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("101", result.get(0).getRoom().getRoomNr());
        assertEquals(calculatedPrice1.doubleValue(), result.get(0).getPrice()); // Adjusted expectation
        assertEquals("102", result.get(1).getRoom().getRoomNr());
        assertEquals(calculatedPrice2.doubleValue(), result.get(1).getPrice()); // Adjusted expectation

        verify(roomRepository, times(1)).findAvailableRooms(startDate, endDate, minOccupancy);
        verify(pricingService, times(1)).calculatePrice(room1, startDate, endDate);
        verify(pricingService, times(1)).calculatePrice(room2, startDate, endDate);
    }

    @Test
    void availableRooms_NoRoomsFound_ReturnsEmptyList() {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        when(roomRepository.findAvailableRooms(startDate, endDate, minOccupancy)).thenReturn(Arrays.asList());

        List<RoomDto> result = roomService.availableRooms(startDate, endDate, minOccupancy);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(roomRepository, times(1)).findAvailableRooms(startDate, endDate, minOccupancy);
        verify(pricingService, never()).calculatePrice(any(Room.class), any(LocalDate.class), any(LocalDate.class));
    }
}
