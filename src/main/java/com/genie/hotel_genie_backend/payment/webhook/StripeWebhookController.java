package com.genie.hotel_genie_backend.payment.webhook;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.genie.hotel_genie_backend.booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/webhook")
public class StripeWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${stripe.secretWebHookKey}")
    private String endpointSecret;

    @Value("${stripe.secretKey}")
    private String stripeApiKey;

    @Autowired
    private BookingService bookingService;

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        
        if (sigHeader == null) {
            return ResponseEntity.badRequest().body("No Stripe signature header");
        }

        Event event;
        
        try {
            // Verify the webhook signature
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (SignatureVerificationException e) {
            logger.error("⚠️  Webhook signature verification failed.", e);
            return ResponseEntity.badRequest().body("Invalid signature");
        } catch (Exception e) {
            logger.error("⚠️  Webhook error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Webhook error");
        }

        // Handle the event
        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentIntentSucceeded(event);
                break;
            case "payment_intent.payment_failed":
                handlePaymentIntentFailed(event);
                break;
            default:
                logger.warn("Unhandled event type: {}", event.getType());
        }

        return ResponseEntity.ok("Success");
    }

    private void handlePaymentIntentSucceeded(Event event) {
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = null;
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        }

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            logger.info("Payment for {} succeeded.", paymentIntent.getId());
            
            // Extract metadata from the payment intent
            String roomNr = paymentIntent.getMetadata().get("roomNr");
            String startDateStr = paymentIntent.getMetadata().get("startDate");
            String clientEmail = paymentIntent.getMetadata().get("clientEmail");
            
            if (roomNr != null && startDateStr != null && clientEmail != null) {
                try {
                    LocalDate startDate = LocalDate.parse(startDateStr);
                    // Update the booking status to PAID
                    bookingService.updateBookingStatus(roomNr, startDate, clientEmail, "PAID");
                    logger.info("Updated booking status to PAID for room {} starting {}", roomNr, startDate);
                } catch (Exception e) {
                    logger.error("Error updating booking status", e);
                }
            }
        }
    }

    private void handlePaymentIntentFailed(Event event) {
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = null;
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        }

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            logger.warn("Payment for {} failed: {}", 
                paymentIntent.getId(), 
                paymentIntent.getLastPaymentError() != null ? 
                    paymentIntent.getLastPaymentError().getMessage() : "No error details");
        }
    }
}