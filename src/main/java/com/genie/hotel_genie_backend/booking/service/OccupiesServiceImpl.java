package com.genie.hotel_genie_backend.booking.service;

import com.genie.hotel_genie_backend.booking.model.Booking;
import com.genie.hotel_genie_backend.user.model.Client;
import com.genie.hotel_genie_backend.booking.model.Occupies;
import com.genie.hotel_genie_backend.booking.model.OccupiesId;
import com.genie.hotel_genie_backend.shared.exception.ResourceNotFoundException;
import com.genie.hotel_genie_backend.booking.repository.BookingRepository;
import com.genie.hotel_genie_backend.user.repository.ClientRepository;
import com.genie.hotel_genie_backend.booking.repository.OccupiesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OccupiesServiceImpl implements OccupiesService {

    @Autowired
    private OccupiesRepository occupiesRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public List<Occupies> getAllOccupies() {
        return occupiesRepository.findAll();
    }

    public Optional<Occupies> getOccupiesById(OccupiesId occupiesId) {
        return occupiesRepository.findById(occupiesId);
    }

    public Occupies createOccupies(Occupies occupies) {
        return occupiesRepository.save(occupies);
    }

    public boolean deleteOccupies(OccupiesId occupiesId) {
        return occupiesRepository.findById(occupiesId).map(occupies -> {
            occupiesRepository.delete(occupies);
            return true;
        }).orElse(false);
    }

    public Client getClientByEmail(String email) {
        return clientRepository.findById(email)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with email: " + email));
    }

    public Booking getBookingByStartDateAndRoomNr(LocalDate startDate, String roomNr) {
        return bookingRepository.findByStartDateAndRoomNr(startDate, roomNr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with start date: " + startDate + " and room number: " + roomNr));
    }
}