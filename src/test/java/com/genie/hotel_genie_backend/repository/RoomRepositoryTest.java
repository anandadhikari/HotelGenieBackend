package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.BookingId;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test") // Use a test-specific profile if you have one
class RoomRepositoryTest {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private TestEntityManager entityManager; // Used to persist entities directly for testing

    private Room room1;
    private Room room2;
    private Room room3;
    private Client client;

    @BeforeEach
    void setUp() {
        // Clear database before each test
        entityManager.clear();
        entityManager.flush();

        // Create test data
        room1 = new Room("101", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        room2 = new Room("102", 1, 3, true, 15000L, "Deluxe", true, true, true, true, false, "TV, AC, Balcony", 4.5, "Family");
        room3 = new Room("103", 2, 4, true, 20000L, "Suite", true, true, true, true, true, "All", 5.0, "Luxury");

        client = new Client();
        client.setEmail("test@example.com");
        client.setName("Test Client");
        client.setPassword("encodedPassword"); // Added password
        client.setRole("CLIENT"); // Added role

        // Persist entities
        entityManager.persist(room1);
        entityManager.persist(room2);
        entityManager.persist(room3);
        entityManager.persist(client);
        entityManager.flush();
    }

    @Test
    void findAvailableRooms_NoBookings_ReturnsAllMatchingOccupancy() {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);

        assertNotNull(availableRooms);
        assertEquals(3, availableRooms.size()); // All rooms match minOccupancy 2
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("101")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("102")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("103")));
    }

    @Test
    void findAvailableRooms_WithOverlappingBooking_ReturnsOnlyAvailable() {
        // Book room1 for an overlapping period
        Booking booking = new Booking();
        booking.setId(new BookingId(LocalDate.of(2023, 1, 2), "101")); // Overlaps with 2023-01-01 to 2023-01-05
        booking.setEndDate(LocalDate.of(2023, 1, 4));
        booking.setClient(client);
        booking.setRoom(room1);
        entityManager.persist(booking);
        entityManager.flush();

        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);

        assertNotNull(availableRooms);
        assertEquals(2, availableRooms.size()); // room1 should be excluded
        assertFalse(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("101")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("102")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("103")));
    }

    @Test
    void findAvailableRooms_WithNonOverlappingBooking_ReturnsAllMatchingOccupancy() {
        // Book room1 for a non-overlapping period
        Booking booking = new Booking();
        booking.setId(new BookingId(LocalDate.of(2023, 1, 10), "101"));
        booking.setEndDate(LocalDate.of(2023, 1, 12));
        booking.setClient(client);
        booking.setRoom(room1);
        entityManager.persist(booking);
        entityManager.flush();

        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 2;

        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);

        assertNotNull(availableRooms);
        assertEquals(3, availableRooms.size()); // All rooms should be available
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("101")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("102")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("103")));
    }

    @Test
    void findAvailableRooms_HigherMinOccupancy_ReturnsFewerRooms() {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 1, 5);
        int minOccupancy = 3; // room1 has maxOccupancy 2

        List<Room> availableRooms = roomRepository.findAvailableRooms(startDate, endDate, minOccupancy);

        assertNotNull(availableRooms);
        assertEquals(2, availableRooms.size()); // room1 should be excluded
        assertFalse(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("101")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("102")));
        assertTrue(availableRooms.stream().anyMatch(r -> r.getRoomNr().equals("103")));
    }

    @Test
    void findByRoomNr_Found_ReturnsRoom() {
        Optional<Room> foundRoom = roomRepository.findByRoomNr("101");
        assertTrue(foundRoom.isPresent());
        assertEquals("101", foundRoom.get().getRoomNr());
    }

    @Test
    void findByRoomNr_NotFound_ReturnsEmptyOptional() {
        Optional<Room> foundRoom = roomRepository.findByRoomNr("999");
        assertFalse(foundRoom.isPresent());
    }
}
