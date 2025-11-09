package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.Booking;
import com.genie.hotel_genie_backend.entity.BookingId;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.PaymentStatus;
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
@ActiveProfiles("test")
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Client client1;
    private Client client2;
    private Room room1;
    private Room room2;
    private Booking booking1;
    private Booking booking2;
    private Booking booking3;

    private final LocalDate START_DATE1 = LocalDate.of(2023, 1, 1);
    private final LocalDate END_DATE1 = LocalDate.of(2023, 1, 5);
    private final String ROOM_NR1 = "101";
    private final BookingId BOOKING_ID1 = new BookingId(START_DATE1, ROOM_NR1);

    private final LocalDate START_DATE2 = LocalDate.of(2023, 2, 1);
    private final LocalDate END_DATE2 = LocalDate.of(2023, 2, 5);
    private final String ROOM_NR2 = "102";
    private final BookingId BOOKING_ID2 = new BookingId(START_DATE2, ROOM_NR2);

    @BeforeEach
    void setUp() {
        entityManager.clear();
        entityManager.flush();

        client1 = new Client();
        client1.setEmail("client1@example.com");
        client1.setName("Client One");
        client1.setPassword("pass1");
        client1.setRole("CLIENT");
        entityManager.persist(client1);

        client2 = new Client();
        client2.setEmail("client2@example.com");
        client2.setName("Client Two");
        client2.setPassword("pass2");
        client2.setRole("CLIENT");
        entityManager.persist(client2);

        room1 = new Room("101", 1, 2, true, 10000L, "Standard", false, false, true, true, false, "TV, AC", 4.0, "Couple");
        entityManager.persist(room1);

        room2 = new Room("102", 1, 3, true, 15000L, "Deluxe", true, true, true, true, false, "TV, AC, Balcony", 4.5, "Family");
        entityManager.persist(room2);

        booking1 = new Booking();
        booking1.setId(BOOKING_ID1);
        booking1.setPrice(40000L);
        booking1.setEndDate(END_DATE1);
        booking1.setClient(client1);
        booking1.setRoom(room1);
        booking1.setPaymentStatus(PaymentStatus.PENDING);
        entityManager.persist(booking1);

        booking2 = new Booking();
        booking2.setId(BOOKING_ID2);
        booking2.setPrice(60000L);
        booking2.setEndDate(END_DATE2);
        booking2.setClient(client1);
        booking2.setRoom(room2);
        booking2.setPaymentStatus(PaymentStatus.COMPLETED);
        entityManager.persist(booking2);

        booking3 = new Booking();
        booking3.setId(new BookingId(LocalDate.of(2023, 3, 1), "101"));
        booking3.setPrice(30000L);
        booking3.setEndDate(LocalDate.of(2023, 3, 3));
        booking3.setClient(client2);
        booking3.setRoom(room1);
        booking3.setPaymentStatus(PaymentStatus.PENDING);
        entityManager.persist(booking3);

        entityManager.flush();
    }

    @Test
    void findByClientEmail_ReturnsBookingsForClient() {
        List<Booking> client1Bookings = bookingRepository.findByClientEmail(client1.getEmail());
        assertNotNull(client1Bookings);
        assertEquals(2, client1Bookings.size());
        assertTrue(client1Bookings.stream().anyMatch(b -> b.getId().equals(BOOKING_ID1)));
        assertTrue(client1Bookings.stream().anyMatch(b -> b.getId().equals(BOOKING_ID2)));

        List<Booking> client2Bookings = bookingRepository.findByClientEmail(client2.getEmail());
        assertNotNull(client2Bookings);
        assertEquals(1, client2Bookings.size());
        assertTrue(client2Bookings.stream().anyMatch(b -> b.getId().equals(new BookingId(LocalDate.of(2023, 3, 1), "101"))));
    }

    @Test
    void findByClientEmail_NoBookingsForClient_ReturnsEmptyList() {
        List<Booking> noBookings = bookingRepository.findByClientEmail("nonexistent@example.com");
        assertNotNull(noBookings);
        assertTrue(noBookings.isEmpty());
    }

    @Test
    void findByStartDateAndRoomNr_Found_ReturnsBooking() {
        Optional<Booking> foundBooking = bookingRepository.findByStartDateAndRoomNr(START_DATE1, ROOM_NR1);
        assertTrue(foundBooking.isPresent());
        assertEquals(BOOKING_ID1, foundBooking.get().getId());
        assertEquals(client1.getEmail(), foundBooking.get().getClient().getEmail());
    }

    @Test
    void findByStartDateAndRoomNr_NotFound_ReturnsEmptyOptional() {
        Optional<Booking> foundBooking = bookingRepository.findByStartDateAndRoomNr(LocalDate.of(2023, 1, 1), "999");
        assertFalse(foundBooking.isPresent());

        foundBooking = bookingRepository.findByStartDateAndRoomNr(LocalDate.of(2024, 1, 1), ROOM_NR1);
        assertFalse(foundBooking.isPresent());
    }

    @Test
    void save_PersistsBooking() {
        Booking newBooking = new Booking();
        newBooking.setId(new BookingId(LocalDate.of(2023, 4, 1), "101"));
        newBooking.setPrice(50000L);
        newBooking.setEndDate(LocalDate.of(2023, 4, 5));
        newBooking.setClient(client1);
        newBooking.setRoom(room1);
        newBooking.setPaymentStatus(PaymentStatus.PENDING);

        Booking savedBooking = bookingRepository.save(newBooking);
        entityManager.flush();

        assertNotNull(savedBooking.getId());
        assertEquals(newBooking.getId(), savedBooking.getId());
        Optional<Booking> found = bookingRepository.findById(newBooking.getId());
        assertTrue(found.isPresent());
    }

    @Test
    void delete_RemovesBooking() {
        assertTrue(bookingRepository.existsById(BOOKING_ID1));
        bookingRepository.delete(booking1);
        entityManager.flush();

        assertFalse(bookingRepository.existsById(BOOKING_ID1));
    }
}
