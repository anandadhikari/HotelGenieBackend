package com.genie.hotel_genie_backend.booking.controller;

import com.genie.hotel_genie_backend.booking.dto.BookingDto;
import com.genie.hotel_genie_backend.booking.dto.CheckoutRequest;
import com.genie.hotel_genie_backend.booking.dto.CheckoutResponse;
import com.genie.hotel_genie_backend.booking.model.Booking;
import com.genie.hotel_genie_backend.booking.model.BookingId;
import com.genie.hotel_genie_backend.booking.model.PaymentStatus;
import com.genie.hotel_genie_backend.shared.utils.AuthUtils; // Corrected import
import com.genie.hotel_genie_backend.booking.service.BookingService;
import com.genie.hotel_genie_backend.booking.service.PricingService;
import com.genie.hotel_genie_backend.payment.service.StripeService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking API", description = "Operations related to booking management")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private StripeService stripeService;

    @Autowired
    private PricingService pricingService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get all bookings (Admin only)",
            description = "Retrieves a list of all bookings. Requires ADMIN role.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of all bookings retrieved successfully",
                            content = @Content(schema = @Schema(implementation = BookingDto.class))
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "Forbidden - Access denied"
                    )
            }
    )
    public List<BookingDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{startDate}/{roomNr}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get booking by start date and room number (Admin only)",
            description = "Retrieves a booking by its start date and room number. Requires ADMIN role.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Booking retrieved successfully",
                            content = @Content(schema = @Schema(implementation = Booking.class))
                    )
            }
    )
    public ResponseEntity<?> getBooking(
            @Parameter(description = "Start date for the booking (yyyy-MM-dd)", required = true, example = "2023-12-01")
            @PathVariable LocalDate startDate,

            @Parameter(description = "Room number for the booking", required = true, example = "101")
            @PathVariable String roomNr
    ) {
        BookingId bookingId = new BookingId(startDate, roomNr);
        return bookingService.getBookingById(bookingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(
            summary = "Get bookings for the authenticated client",
            description = "Retrieves a list of bookings for the currently authenticated client.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of bookings retrieved successfully",
                            content = @Content(schema = @Schema(implementation = BookingDto.class))
                    )
            }
    )
    public ResponseEntity<?> getClientBookings() {
        List<Booking> bookings = bookingService.findByClientEmail(AuthUtils.getAuthenticatedEmail());
        List<BookingDto> bookingDTOs = bookings.stream()
                .map(booking -> new BookingDto(
                        booking.getPrice(),
                        booking.getId().getStartDate(),
                        booking.getEndDate(),
                        booking.getId().getRoomNr(),
                        booking.getClient().getEmail(),
                        booking.getRoom()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookingDTOs);
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(
            summary = "Create a new booking",
            description = "Creates a new booking with the provided details. Only users with 'CLIENT' role can access this endpoint.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Booking created successfully",
                            content = @Content(schema = @Schema(implementation = CheckoutResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input")
            }
    )
    public ResponseEntity<?> createBooking(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Booking details to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Booking.class))
            )
            @RequestBody Booking booking
    ) throws StripeException {
        Long price = pricingService.calculatePrice(booking.getId().getRoomNr(), booking.getId().getStartDate(), booking.getEndDate());

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setAmount(price * 100);
        checkoutRequest.setSuccessUrl("http://localhost:5173/success?session_id={CHECKOUT_SESSION_ID}");
        checkoutRequest.setCancelUrl("http://localhost:5173/cancel?session_id={CHECKOUT_SESSION_ID}");

        String clientEmail = AuthUtils.getAuthenticatedEmail();
        
        Map<String, String> metadata = new HashMap<>();
        metadata.put("roomNr", booking.getId().getRoomNr());
        metadata.put("startDate", booking.getId().getStartDate().toString());
        metadata.put("endDate", booking.getEndDate().toString());
        metadata.put("clientEmail", clientEmail);
        checkoutRequest.setMetadata(metadata);

        CheckoutResponse checkoutResponse = stripeService.createCheckoutSession(
                booking.getId().getRoomNr(), 
                booking.getId().getStartDate(), 
                booking.getEndDate(), 
                checkoutRequest
        );

        booking.setPrice(price);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        bookingService.createBooking(booking, clientEmail, booking.getId().getRoomNr());

        return ResponseEntity.ok(checkoutResponse);
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new booking (Admin only)",
            description = "Creates a new booking as an admin. Requires ADMIN role.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Booking created successfully",
                            content = @Content(schema = @Schema(implementation = String.class))
                    )
            }
    )
    public ResponseEntity<?> createBookingAdmin(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Booking details to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookingDto.class))
            )
            @RequestBody BookingDto booking
    ) {
        Booking newBooking = bookingService.createBookingAdmin(booking);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Booking successfully created with ID: " + newBooking.getId().hashCode());
    }

    @PutMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update a booking (Admin only)",
            description = "Updates an existing booking as an admin. Requires ADMIN role.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Booking updated successfully",
                            content = @Content(schema = @Schema(implementation = String.class))
                    )
            }
    )
    public ResponseEntity<?> updateBookingAdmin(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated booking details",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookingDto.class))
            )
            @RequestBody BookingDto bookingDto
    ) {
        Booking updatedBooking = bookingService.updateBooking(bookingDto);
        return ResponseEntity.ok("Booking successfully updated with ID: " + updatedBooking.getId().hashCode());
    }

    @DeleteMapping("/admin/{startDate}/{roomNr}")
    @Operation(
            summary = "Delete a booking (Admin only)",
            description = "Deletes a booking by its start date and room number. Requires ADMIN role.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Booking deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Booking not found"
                    )
            }
    )
    public ResponseEntity<?> deleteBookingAdmin(
            @Parameter(description = "Start date for the booking (yyyy-MM-dd)", required = true, example = "2023-12-01")
            @PathVariable LocalDate startDate,

            @Parameter(description = "Room number for the booking", required = true, example = "101")
            @PathVariable String roomNr
    ) {
        BookingId bookingId = new BookingId(startDate, roomNr);
        boolean deleted = bookingService.deleteBookingAdmin(bookingId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{startDate}/{roomNr}")
    @Operation(
            summary = "Delete a booking",
            description = "Deletes a booking by its start date and room number.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Booking deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Booking not found"
                    )
            }
    )
    public ResponseEntity<?> deleteBooking(
            @Parameter(description = "Start date for the booking (yyyy-MM-dd)", required = true, example = "2023-12-01")
            @PathVariable LocalDate startDate,

            @Parameter(description = "Room number for the booking", required = true, example = "101")
            @PathVariable String roomNr
    ) {
        BookingId bookingId = new BookingId(startDate, roomNr);
        boolean deleted = bookingService.deleteBooking(bookingId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
