package com.genie.hotel_genie_backend.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class BookingId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "room_nr")
    private String roomNr;

    // Override equals and hashCode for composite key
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookingId bookingId = (BookingId) o;
        return Objects.equals(startDate, bookingId.startDate) &&
                Objects.equals(roomNr, bookingId.roomNr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startDate, roomNr);
    }
}