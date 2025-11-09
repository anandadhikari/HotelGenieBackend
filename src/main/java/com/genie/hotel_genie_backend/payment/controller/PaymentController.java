package com.genie.hotel_genie_backend.payment.controller;

import com.genie.hotel_genie_backend.payment.service.StripeService;
import com.stripe.model.checkout.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/payments") // Changed from "/api/payments" to "/api/stripe"
@Tag(name = "Payment API", description = "Operations related to payment processing")
public class PaymentController {

    @Autowired
    private StripeService stripeService;

    @GetMapping("/get-session")
    @Operation(
            summary = "Get Stripe session details",
            description = "Retrieves details of a Stripe checkout session by session ID",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Session details retrieved successfully",
                            content = @Content(schema = @Schema(implementation = Map.class))
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Failed to retrieve session details"
                    )
            }
    )
    public ResponseEntity<?> getSessionDetails(
            @Parameter(
                    example = "cs_test_a1b2c3d4e5f6g7h8i9j0"
            )
            @RequestParam("session_id") String sessionId
    ) {
        try {
            // Retrieve session details from Stripe
            Session session = stripeService.getSessionDetails(sessionId);

            // Create a map/Dto with the required fields
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("amount_total", session.getAmountTotal());
            responseData.put("metadata", session.getMetadata());
            responseData.put("payment_status", session.getStatus());
            responseData.put("status", session.getStatus());

            return ResponseEntity.ok(responseData);
        } catch (Exception e) {
            // Handle all other exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to retrieve session details: " + e.getMessage());
        }
    }
}
