package com.genie.hotel_genie_backend.payment.service;

import com.genie.hotel_genie_backend.booking.dto.CheckoutRequest;
import com.genie.hotel_genie_backend.booking.dto.CheckoutResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

import java.time.LocalDate;

public interface StripeService {
    CheckoutResponse createCheckoutSession(String roomNr, LocalDate startDate, LocalDate endDate, CheckoutRequest checkoutRequest) throws StripeException;
    Session getSessionDetails(String sessionId);
}
