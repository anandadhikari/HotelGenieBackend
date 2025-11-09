package com.genie.hotel_genie_backend.booking.repository;

import com.genie.hotel_genie_backend.booking.model.Occupies;
import com.genie.hotel_genie_backend.booking.model.OccupiesId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OccupiesRepository extends JpaRepository<Occupies, OccupiesId> {
    // OccupiesId corresponds to the type of the composite primary key
}