package com.genie.hotel_genie_backend.user.controller;

import com.genie.hotel_genie_backend.user.dto.AccountResponseDto;
import com.genie.hotel_genie_backend.user.dto.AccountUpdateDto;
import com.genie.hotel_genie_backend.payment.dto.PaymentDetailsDto; // Corrected import
import com.genie.hotel_genie_backend.user.service.AccountService;
import com.genie.hotel_genie_backend.shared.utils.AuthUtils; // To get authenticated user's email

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account") // This matches your frontend's PUT request path
@RequiredArgsConstructor // For constructor injection of AccountService
@Tag(name = "Account Management", description = "Endpoints for authenticated user's account details")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')") // Allow both roles to view their own account
    @Operation(
            summary = "Get authenticated user's account details",
            description = "Retrieves details for the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Account details retrieved successfully",
                            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Account not found")
            }
    )
    public ResponseEntity<AccountResponseDto> getAccountDetails() {
        String authenticatedEmail = AuthUtils.getAuthenticatedEmail();
        AccountResponseDto accountDetails = accountService.getAccountDetails(authenticatedEmail);
        return ResponseEntity.ok(accountDetails);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')") // Allow both roles to update their own account
    @Operation(
            summary = "Update authenticated user's account details",
            description = "Updates details for the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Account updated successfully",
                            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Account not found")
            }
    )
    public ResponseEntity<AccountResponseDto> updateAccount(@RequestBody AccountUpdateDto updateDto) {
        String authenticatedEmail = AuthUtils.getAuthenticatedEmail();
        AccountResponseDto updatedAccount = accountService.updateAccount(authenticatedEmail, updateDto);
        return ResponseEntity.ok(updatedAccount);
    }

    @PutMapping("/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    @Operation(
            summary = "Update authenticated user's payment details",
            description = "Updates payment details for the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment details updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Account not found")
            }
    )
    public ResponseEntity<String> updatePaymentDetails(@RequestBody PaymentDetailsDto paymentDetailsDto) {
        String authenticatedEmail = AuthUtils.getAuthenticatedEmail();
        accountService.updatePaymentDetails(authenticatedEmail, paymentDetailsDto);
        return ResponseEntity.ok("Payment details updated successfully");
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    @Operation(
            summary = "Delete authenticated user's account",
            description = "Deletes the currently authenticated user's account.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Account deleted successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Account not found")
            }
    )
    public ResponseEntity<String> deleteAccount() {
        String authenticatedEmail = AuthUtils.getAuthenticatedEmail();
        accountService.deleteAccount(authenticatedEmail);
        return ResponseEntity.ok("Account deleted successfully");
    }
}
