package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.entity.Admin;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.repository.AdminRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Client client;
    private Admin admin;

    private final String CLIENT_EMAIL = "client@example.com";
    private final String ADMIN_EMAIL = "admin@example.com";
    private final String NON_EXISTENT_EMAIL = "nonexistent@example.com";

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setPassword("clientPass");
        client.setRole("CLIENT");

        admin = new Admin();
        admin.setEmail(ADMIN_EMAIL);
        admin.setPassword("adminPass");
        admin.setRole("ADMIN");
    }

    @Test
    void loadUserByUsername_ClientFound_ReturnsClientUserDetails() {
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        // No need to stub adminRepository.findByEmail if client is found first
        // when(adminRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.empty());

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(CLIENT_EMAIL);

        assertNotNull(userDetails);
        assertEquals(CLIENT_EMAIL, userDetails.getUsername());
        assertEquals("clientPass", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT")));
        verify(clientRepository, times(1)).findByEmail(CLIENT_EMAIL);
        verify(adminRepository, never()).findByEmail(CLIENT_EMAIL); // Changed to never()
    }

    @Test
    void loadUserByUsername_AdminFound_ReturnsAdminUserDetails() {
        when(clientRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(ADMIN_EMAIL);

        assertNotNull(userDetails);
        assertEquals(ADMIN_EMAIL, userDetails.getUsername());
        assertEquals("adminPass", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        verify(clientRepository, times(1)).findByEmail(ADMIN_EMAIL);
        verify(adminRepository, times(1)).findByEmail(ADMIN_EMAIL);
    }

    @Test
    void loadUserByUsername_UserNotFound_ThrowsUsernameNotFoundException() {
        when(clientRepository.findByEmail(NON_EXISTENT_EMAIL)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(NON_EXISTENT_EMAIL)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername(NON_EXISTENT_EMAIL);
        });

        assertEquals("User not found with email: " + NON_EXISTENT_EMAIL, exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(NON_EXISTENT_EMAIL);
        verify(adminRepository, times(1)).findByEmail(NON_EXISTENT_EMAIL);
    }
}
