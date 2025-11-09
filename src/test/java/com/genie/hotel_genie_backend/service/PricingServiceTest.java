package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.entity.Room;
import com.genie.hotel_genie_backend.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private PricingService pricingService;

    private Room room;
    private final String ROOM_NR = "101";
    private final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    private final LocalDate END_DATE = LocalDate.of(2023, 1, 5); // 4 days

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setRoomNr(ROOM_NR);
        room.setBasePrice(10000L); // 100.00
    }

    @Test
    void calculatePrice_WithRoomNr_Success() {
        when(roomRepository.findByRoomNr(ROOM_NR)).thenReturn(Optional.of(room));

        Long price = pricingService.calculatePrice(ROOM_NR, START_DATE, END_DATE);

        assertNotNull(price);
        assertEquals(40000L, price); // 10000 * 4 days
        verify(roomRepository, times(1)).findByRoomNr(ROOM_NR);
    }

    @Test
    void calculatePrice_WithRoomNr_RoomNotFound_ThrowsRuntimeException() {
        when(roomRepository.findByRoomNr(ROOM_NR)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            pricingService.calculatePrice(ROOM_NR, START_DATE, END_DATE);
        });

        assertEquals("Room not found", exception.getMessage());
        verify(roomRepository, times(1)).findByRoomNr(ROOM_NR);
    }

    @Test
    void calculatePrice_WithRoomObject_Success() {
        Long price = pricingService.calculatePrice(room, START_DATE, END_DATE);

        assertNotNull(price);
        assertEquals(40000L, price); // 10000 * 4 days
        verifyNoInteractions(roomRepository); // Should not interact with repository
    }

    @Test
    void calculatePrice_WithRoomObject_ZeroDays_ReturnsZero() {
        LocalDate sameDay = LocalDate.of(2023, 1, 1);
        Long price = pricingService.calculatePrice(room, sameDay, sameDay);

        assertNotNull(price);
        assertEquals(0L, price);
    }

    @Test
    void calculatePrice_WithRoomObject_NegativeDays_ReturnsNegative() {
        LocalDate invalidStartDate = LocalDate.of(2023, 1, 5);
        LocalDate invalidEndDate = LocalDate.of(2023, 1, 1); // -4 days
        Long price = pricingService.calculatePrice(room, invalidStartDate, invalidEndDate);

        assertNotNull(price);
        assertEquals(-40000L, price); // This is expected behavior based on current implementation
    }
}
