package com.genie.hotel_genie_backend.payment.service;

import com.genie.hotel_genie_backend.booking.dto.CheckoutRequest;
import com.genie.hotel_genie_backend.booking.dto.CheckoutResponse;
import com.genie.hotel_genie_backend.shared.exception.PaymentProcessingException;
import com.genie.hotel_genie_backend.shared.utils.AuthUtils;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class StripeServiceImpl implements StripeService {
    private static final Logger logger = LoggerFactory.getLogger(StripeServiceImpl.class);
    private static final String CURRENCY = "inr";
    private static final String PAYMENT_MODE = "payment";
    private static final SessionCreateParams.ShippingAddressCollection.AllowedCountry COUNTRY = 
        SessionCreateParams.ShippingAddressCollection.AllowedCountry.IN;
    
    // Supported payment method types for India
    private List<SessionCreateParams.PaymentMethodType> getPaymentMethodTypes() {
        return Arrays.asList(
            SessionCreateParams.PaymentMethodType.CARD);
    }

    @Value("${stripe.secretKey}")
    private String stripeApiKey;

    @PostConstruct
    public void init() {
        logger.info("Initializing Stripe with API key: {}", 
            StringUtils.hasText(stripeApiKey) ? "[set]" : "[not set]");
            
        if (!StringUtils.hasText(stripeApiKey)) {
            logger.error("Stripe API key is not configured. Please set the STRIPE_SECRET_KEY environment variable.");
            throw new IllegalStateException("Stripe API key is not configured. Please check your environment variables.");
        }
        
        try {
            Stripe.apiKey = stripeApiKey;
            com.stripe.model.Account.retrieve();
            logger.info("Stripe initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize Stripe: {}", e.getMessage(), e);
            throw new IllegalStateException("Failed to initialize Stripe: " + e.getMessage(), e);
        }
    }

    public CheckoutResponse createCheckoutSession(String roomNr, LocalDate startDate, LocalDate endDate, 
                                                 CheckoutRequest checkoutRequest) {
        logger.info("Creating checkout session for room {} ({} to {})", roomNr, startDate, endDate);
        
        try {
            validateInputs(roomNr, startDate, endDate, checkoutRequest);
            
            String emailUser = AuthUtils.getAuthenticatedEmail();
            logger.debug("Using email for checkout: {}", emailUser);
            
            logger.debug("Building session parameters...");
            SessionCreateParams params = buildSessionParams(roomNr, startDate, endDate, checkoutRequest, emailUser);
            
            logger.debug("Creating Stripe session...");
            Session session = Session.create(params);
            
            logger.info("Successfully created Stripe session: {}", session.getId());
            return CheckoutResponse.builder()
                    .checkoutId(session.getId())
                    .status("SUCCESS")
                    .checkoutLink(session.getUrl())
                    .message("Payment session created successfully")
                    .build();
                    
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating checkout session: {}", e.getMessage());
            throw e;
        } catch (StripeException e) {
            String errorMsg = String.format("Stripe API error creating session: %s (Code: %s, Status: %s)", 
                e.getMessage(), 
                e.getCode() != null ? e.getCode() : "N/A", 
                e.getStatusCode());
            logger.error(errorMsg, e);
            throw new PaymentProcessingException("Failed to create payment session: " + e.getMessage(), 
                                             e, 
                                             HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            logger.error("Unexpected error creating checkout session: {}", e.getMessage(), e);
            throw new PaymentProcessingException("An unexpected error occurred while creating payment session", 
                                             e, 
                                             HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void validateInputs(String roomNr, LocalDate startDate, LocalDate endDate, CheckoutRequest request) {
        if (!StringUtils.hasText(roomNr)) {
            throw new IllegalArgumentException("Room number cannot be empty");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }
        if (request == null || !StringUtils.hasText(request.getSuccessUrl()) || 
            !StringUtils.hasText(request.getCancelUrl()) || request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Invalid checkout request parameters");
        }
    }

    private SessionCreateParams buildSessionParams(String roomNr, LocalDate startDate, LocalDate endDate, 
                                                 CheckoutRequest request, String emailUser) {
        logger.debug("Building session parameters for room {} ({} to {})", roomNr, startDate, endDate);
        
        SessionCreateParams.LineItem lineItem = createLineItem(request.getAmount());
        
        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(buildSuccessUrl(request.getSuccessUrl()))
                .setCancelUrl(request.getCancelUrl())
                .addAllPaymentMethodType(getPaymentMethodTypes())
                .addLineItem(lineItem)
                .setCustomerEmail(emailUser)
                .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                .setPhoneNumberCollection(
                    SessionCreateParams.PhoneNumberCollection.builder()
                        .setEnabled(true)
                        .build()
                )
                .putMetadata("emailUser", emailUser)
                .putMetadata("roomNr", roomNr)
                .putMetadata("startDate", startDate.toString())
                .putMetadata("endDate", endDate.toString())
                .putAllMetadata(request.getMetadata())
                .setPaymentIntentData(
                    SessionCreateParams.PaymentIntentData.builder()
                        .setSetupFutureUsage(SessionCreateParams.PaymentIntentData.SetupFutureUsage.OFF_SESSION)
                        .build()
                )
                .setPaymentMethodOptions(
                    SessionCreateParams.PaymentMethodOptions.builder()
                        .setCard(
                            SessionCreateParams.PaymentMethodOptions.Card.builder()
                                .setSetupFutureUsage(SessionCreateParams.PaymentMethodOptions.Card.SetupFutureUsage.OFF_SESSION)
                                .build()
                        )
                        .build()
                );
                
        if (requiresShipping()) {
            paramsBuilder.setShippingAddressCollection(
                SessionCreateParams.ShippingAddressCollection.builder()
                    .addAllowedCountry(COUNTRY)
                    .build()
            );
        }
        
        return paramsBuilder.build();
    }
    
    private boolean requiresShipping() {
        // For now, returning false as hotel bookings typically don't require shipping
        return false;
    }

    private String buildSuccessUrl(String baseUrl) {
        return baseUrl + (baseUrl.contains("?") ? "&" : "?") + "session_id={CHECKOUT_SESSION_ID}";
    }

    private SessionCreateParams.LineItem createLineItem(Long amount) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(
                    SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency(CURRENCY)
                        .setUnitAmount(amount)
                        .setProductData(
                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName("Room Booking")
                                .build())
                        .build())
                .build();
    }

    public Session getSessionDetails(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            throw new IllegalArgumentException("Session ID cannot be empty");
        }
        
        try {
            return Session.retrieve(sessionId);
        } catch (StripeException e) {
            logger.error("Error retrieving Stripe session {}: {}", sessionId, e.getMessage(), e);
            throw new PaymentProcessingException("Failed to retrieve payment session", e, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}