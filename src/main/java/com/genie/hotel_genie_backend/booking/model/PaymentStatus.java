package com.genie.hotel_genie_backend.booking.model;

public enum PaymentStatus {
    PENDING,    // Payment is pending
    COMPLETED,  // Payment is completed successfully
    FAILED,     // Payment failed
    REFUNDED    // Payment was refunded
}
