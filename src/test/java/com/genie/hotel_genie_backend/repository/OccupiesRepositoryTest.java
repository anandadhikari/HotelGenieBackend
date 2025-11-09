package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.BookingId;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.Occupies;
import com.genie.hotel_genie_backend.entity.OccupiesId;
import com.genie.hotel_genie_backend.entity.PaymentStatus;
import com.genie.hotel_genie_backend.entity.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class OccupiesRepositoryTest {

    @Autowired
    private OccupiesRepository occupiesRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Client client;
    private Room room;
    private Booking booking;
    private Occupies occupies;
    private OccupiesId occupiesId;

    private final String CLIENT_EMAIL = "client@example.com";
    private final String ROOM_NR = "101";
    private final LocalDate BOOKING_START_DATE = LocalDate.of(2023, 1, 1);
    private final LocalDate BOOKING_END_DATE = LocalDate.of(2023, 1, 5);

    @BeforeEach
    void setUp() {
        entityManager.clear();
        entityManager.flush();

        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setName("Test Client");
        client.setPassword("pass");
        client.setRole("CLIENT");
        entityManager.persist(client);

        room = new Room("101", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        entityManager.persist(room);

        booking = new Booking();
        booking.setId(new BookingId(BOOKING_START_DATE, ROOM_NR));
        booking.setPrice(40000L);
        booking.setEndDate(BOOKING_END_DATE);
        booking.setClient(client);
        booking.setRoom(room);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        entityManager.persist(booking);

        occupiesId = new OccupiesId(CLIENT_EMAIL, BOOKING_START_DATE, ROOM_NR);
        occupies = new Occupies(occupiesId, client, booking);
        entityManager.persist(occupies);
        entityManager.flush();
    }

    @Test
    void findById_Found_ReturnsOccupies() {
        Optional<Occupies> foundOccupies = occupiesRepository.findById(occupiesId);
        assertTrue(foundOccupies.isPresent());
        assertEquals(occupiesId, foundOccupies.get().getId());
        assertEquals(client.getEmail(), foundOccupies.get().getClient().getEmail());
        assertEquals(booking.getId().getStartDate(), foundOccupies.get().getBooking().getId().getStartDate());
    }

    @Test
    void findById_NotFound_ReturnsEmptyOptional() {
        OccupiesId nonexistentId = new OccupiesId("nonexistent@example.com", LocalDate.of(2023, 1, 1), "999");
        Optional<Occupies> foundOccupies = occupiesRepository.findById(nonexistentId);
        assertFalse(foundOccupies.isPresent());
    }

    @Test
    void save_PersistsOccupies() {
        Client newClient = new Client();
        newClient.setEmail("newclient@example.com");
        newClient.setName("New Client");
        newClient.setPassword("newpass");
        newClient.setRole("CLIENT");
        entityManager.persist(newClient);

        Room newRoom = new Room("102", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        entityManager.persist(newRoom);

        Booking newBooking = new Booking();
        newBooking.setId(new BookingId(LocalDate.of(2023, 2, 1), "102"));
        newBooking.setPrice(40000L);
        newBooking.setEndDate(LocalDate.of(2023, 2, 5));
        newBooking.setClient(newClient);
        newBooking.setRoom(newRoom);
        newBooking.setPaymentStatus(PaymentStatus.PENDING);
        entityManager.persist(newBooking);

        OccupiesId newOccupiesId = new OccupiesId(newClient.getEmail(), newBooking.getId().getStartDate(), newBooking.getId().getRoomNr());
        Occupies newOccupies = new Occupies(newOccupiesId, newClient, newBooking);

        Occupies savedOccupies = occupiesRepository.save(newOccupies);
        entityManager.flush();

        assertNotNull(savedOccupies.getId());
        assertEquals(newOccupiesId, savedOccupies.getId());
        Optional<Occupies> found = occupiesRepository.findById(newOccupiesId);
        assertTrue(found.isPresent());
    }

    @Test
    void delete_RemovesOccupies() {
        assertTrue(occupiesRepository.existsById(occupiesId));
        occupiesRepository.delete(occupies);
        entityManager.flush();

        assertFalse(occupiesRepository.existsById(occupiesId));
    }
}
