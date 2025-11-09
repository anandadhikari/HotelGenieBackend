package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.entity.Admin;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.exception.PasswordChangeIllegalArgumentException;
import com.genie.hotel_genie_backend.repository.AdminRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient; // Updated import
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenWhitelistRedisCacheClient tokenWhitelistRedisCacheClient;

    @InjectMocks
    private UserService userService;

    private Client client;
    private Admin admin;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail("client@example.com");
        client.setPassword("rawPassword");
        client.setName("Test Client");
        client.setRole("CLIENT");

        admin = new Admin();
        admin.setEmail("admin@example.com");
        admin.setPassword("rawPassword");
        admin.setName("Test Admin");
        admin.setRole("ADMIN");
    }

    @Test
    void registerClient_Success() {
        when(clientRepository.existsByEmail(client.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(client.getPassword())).thenReturn("encodedPassword");
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        Client registeredClient = userService.registerClient(client);

        assertNotNull(registeredClient);
        assertEquals("encodedPassword", registeredClient.getPassword());
        assertEquals("CLIENT", registeredClient.getRole());
        verify(clientRepository, times(1)).existsByEmail(client.getEmail());
        verify(passwordEncoder, times(1)).encode("rawPassword");
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void registerClient_EmailAlreadyRegistered_ThrowsException() {
        when(clientRepository.existsByEmail(client.getEmail())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerClient(client);
        });

        assertEquals("Email already registered", exception.getMessage());
        verify(clientRepository, times(1)).existsByEmail(client.getEmail());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void registerAdmin_Success() {
        when(adminRepository.existsByEmail(admin.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(admin.getPassword())).thenReturn("encodedPassword");
        when(adminRepository.save(any(Admin.class))).thenReturn(admin);

        Admin registeredAdmin = userService.registerAdmin(admin);

        assertNotNull(registeredAdmin);
        assertEquals("encodedPassword", registeredAdmin.getPassword());
        assertEquals("ADMIN", registeredAdmin.getRole());
        verify(adminRepository, times(1)).existsByEmail(admin.getEmail());
        verify(passwordEncoder, times(1)).encode("rawPassword");
        verify(adminRepository, times(1)).save(admin);
    }

    @Test
    void registerAdmin_EmailAlreadyRegistered_ThrowsException() {
        when(adminRepository.existsByEmail(admin.getEmail())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerAdmin(admin);
        });

        assertEquals("Email already registered", exception.getMessage());
        verify(adminRepository, times(1)).existsByEmail(admin.getEmail());
        verify(passwordEncoder, never()).encode(anyString());
        verify(adminRepository, never()).save(any(Admin.class));
    }

    @Test
    void changePassword_Client_Success() {
        String email = client.getEmail();
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";
        String encodedOldPassword = "encodedOldPassword";
        String encodedNewPassword = "encodedNewPassword";

        client.setPassword(encodedOldPassword); // Set encoded old password to client object

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(adminRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email);

        userService.changePassword(email, oldPassword, newPassword, confirmPassword);

        assertEquals(encodedNewPassword, client.getPassword());
        verify(clientRepository, times(1)).findByEmail(email);
        verify(adminRepository, times(1)).findByEmail(email);
        verify(passwordEncoder, times(1)).matches(oldPassword, encodedOldPassword);
        verify(passwordEncoder, times(1)).encode(newPassword);
        verify(clientRepository, times(1)).save(client);
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email);
    }

    @Test
    void changePassword_Admin_Success() {
        String email = admin.getEmail();
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";
        String encodedOldPassword = "encodedOldPassword";
        String encodedNewPassword = "encodedNewPassword";

        admin.setPassword(encodedOldPassword); // Set encoded old password to admin object

        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(email)).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);
        when(adminRepository.save(any(Admin.class))).thenReturn(admin);
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email);

        userService.changePassword(email, oldPassword, newPassword, confirmPassword);

        assertEquals(encodedNewPassword, admin.getPassword());
        verify(clientRepository, times(1)).findByEmail(email);
        verify(adminRepository, times(1)).findByEmail(email);
        verify(passwordEncoder, times(1)).matches(oldPassword, encodedOldPassword);
        verify(passwordEncoder, times(1)).encode(newPassword);
        verify(adminRepository, times(1)).save(admin);
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email);
    }

    @Test
    void changePassword_MismatchedNewPasswords_ThrowsException() {
        String email = client.getEmail();
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "mismatchedPassword";

        PasswordChangeIllegalArgumentException exception = assertThrows(PasswordChangeIllegalArgumentException.class, () -> {
            userService.changePassword(email, oldPassword, newPassword, confirmPassword);
        });

        assertEquals("New password and confirmation password do not match.", exception.getMessage());
        verify(clientRepository, never()).findByEmail(anyString());
        verify(adminRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
        verify(adminRepository, never()).save(any(Admin.class));
        verify(tokenWhitelistRedisCacheClient, never()).delete(anyString());
    }

    @Test
    void changePassword_UserNotFound_ThrowsException() {
        String email = "nonexistent@example.com";
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";

        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(adminRepository.findByEmail(email)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userService.changePassword(email, oldPassword, newPassword, confirmPassword);
        });

        assertEquals("User not found with email: " + email, exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(email);
        verify(adminRepository, times(1)).findByEmail(email);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
        verify(adminRepository, never()).save(any(Admin.class));
        verify(tokenWhitelistRedisCacheClient, never()).delete(anyString());
    }

    @Test
    void changePassword_IncorrectOldPassword_ThrowsException() {
        String email = client.getEmail();
        String oldPassword = "wrongOldPassword";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";
        String encodedOldPassword = "correctEncodedOldPassword";

        client.setPassword(encodedOldPassword);

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(adminRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(false);

        PasswordChangeIllegalArgumentException exception = assertThrows(PasswordChangeIllegalArgumentException.class, () -> {
            userService.changePassword(email, oldPassword, newPassword, confirmPassword);
        });

        assertEquals("Old password is incorrect.", exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(email);
        verify(adminRepository, times(1)).findByEmail(email);
        verify(passwordEncoder, times(1)).matches(oldPassword, encodedOldPassword);
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
        verify(adminRepository, never()).save(any(Admin.class));
        verify(tokenWhitelistRedisCacheClient, never()).delete(anyString());
    }
}
