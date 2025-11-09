package com.genie.hotel_genie_backend.auth.controller;

import com.genie.hotel_genie_backend.auth.dto.AuthResponseDto;
import com.genie.hotel_genie_backend.auth.dto.LoginDto;
import com.genie.hotel_genie_backend.auth.dto.ValidationResponseDto;
import com.genie.hotel_genie_backend.user.model.Admin;
import com.genie.hotel_genie_backend.user.model.Client;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils;
import com.genie.hotel_genie_backend.auth.service.AuthService;
import com.genie.hotel_genie_backend.user.service.UserService;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication API", description = "Operations related to user authentication and registration")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private TokenWhitelistRedisCacheClient redisCacheClient;

    @PostMapping("/client/register")
    @Operation(
            summary = "Register a new client",
            description = "Registers a new client with the provided details",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Client registered successfully",
                            content = @Content(schema = @Schema(implementation = String.class))
                    )
            }
    )
    public ResponseEntity<?> registerClient(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Client details to register",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Client.class))
            )
            @RequestBody Client client
    ) {
        userService.registerClient(client); // Register the client
        return ResponseEntity.ok("Client registered successfully");
    }

    @PostMapping("/admin/register")
    @Operation(
            summary = "Register a new admin",
            description = "Registers a new admin with the provided details",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Admin registered successfully",
                            content = @Content(schema = @Schema(implementation = String.class))
                    )
            }
    )
    public ResponseEntity<?> registerAdmin(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Admin details to register",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Admin.class))
            )
            @RequestBody Admin admin
    ) {
        userService.registerAdmin(admin); // Register the admin
        return ResponseEntity.ok("Admin registered successfully");
    }

    @PostMapping("/login")
    @Operation(
            summary = "User login",
            description = "Authenticates a user (client or admin) and returns a JWT token and role",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Login successful",
                            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
                    )
            }
    )
    public ResponseEntity<?> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Login credentials",
                    required = true,
                    content = @Content(schema = @Schema(implementation = LoginDto.class))
            )
            @RequestBody LoginDto loginDto
    ) {
        // Authenticate the user and retrieve the token and role
        String[] tokenAndRole = authService.login(loginDto).split(",");
        String token = tokenAndRole[0];
        String role = tokenAndRole[1];

        // Prepare the response with the token and role
        AuthResponseDto authResponseDto = new AuthResponseDto();
        authResponseDto.setAccessToken(token);
        authResponseDto.setRole(role);

        return ResponseEntity.ok(authResponseDto);
    }

    @PostMapping("/validate-token")
    @Operation(
            summary = "Validate JWT token",
            description = "Validates the provided JWT token and returns the username if valid",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Token is valid",
                            content = @Content(schema = @Schema(implementation = ValidationResponseDto.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Missing or invalid Authorization header"
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Invalid or expired token"
                    )
            }
    )
    public ResponseEntity<ValidationResponseDto> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(new ValidationResponseDto(false, "Missing or invalid Authorization header"));
        }

        try {
            String token = authHeader.substring(7);
            String username = jwtUtils.getUsername(token);
            
            if (jwtUtils.validateToken(token) && redisCacheClient.isTokenWhitelisted(username, token)) {
                return ResponseEntity.ok(new ValidationResponseDto(true, username));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ValidationResponseDto(false, "Invalid or expired token"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ValidationResponseDto(false, "Invalid or expired token"));
        }
    }

    @PostMapping("/logout")
    @Operation(
            summary = "Logout user",
            description = "Invalidates the current user's authentication token",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully logged out",
                            content = @Content(schema = @Schema(implementation = Map.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Missing or invalid Authorization header"
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Invalid or expired token"
                    )
            }
    )
    public ResponseEntity<Map<String, String>> logout(
            @RequestHeader(value = "Authorization") String authHeader
    ) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BadCredentialsException("Invalid Authorization header");
        }
        
        try {
            String token = authHeader.substring(7);
            String email = jwtUtils.getUsername(token);
            
            // Invalidate the token in Redis
            redisCacheClient.delete(email);
            
            // Log the logout action
            log.info("User logged out successfully: {}", email);
            
            // Clear the security context
            SecurityContextHolder.clearContext();
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Logged out successfully"
            ));
            
        } catch (JwtException ex) {
            log.error("JWT validation failed during logout: {}", ex.getMessage());
            throw new BadCredentialsException("Invalid or expired token");
        } catch (Exception ex) {
            log.error("Logout failed: {}", ex.getMessage(), ex);
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An error occurred during logout"
            );
        }
    }

    @PatchMapping("/{email}/password")
    @Operation(
            summary = "Update client password",
            description = "Updates the password for a client with the provided email",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Password updated successfully",
                            content = @Content(schema = @Schema(implementation = String.class))
                    )
            }
    )
    public ResponseEntity<?> updateClientPassword(
            @Parameter(
                    description = "Email of the client whose password is to be updated",
                    required = true,
                    example = "client@example.com"
            )
            @PathVariable String email,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Password update details",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Map.class))
            )
            @RequestBody Map<String, String> passwordObject
    ) {
        String oldPassword = passwordObject.get("oldPassword");
        String newPassword = passwordObject.get("newPassword");
        String confirmPassword = passwordObject.get("confirmPassword");
        userService.changePassword(email, oldPassword, newPassword, confirmPassword);
        return ResponseEntity.ok("Password changed successfully!");
    }
}