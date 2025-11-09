package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.dto.ClientResponseDto;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.PaymentType;
import com.genie.hotel_genie_backend.repository.AdminRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient; // Updated import
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private TokenWhitelistRedisCacheClient tokenWhitelistRedisCacheClient;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private ClientService clientService;

    private Client client1;
    private Client client2;

    @BeforeEach
    void setUp() {
        client1 = new Client();
        client1.setEmail("client1@example.com");
        client1.setName("Client One");
        client1.setPhone("1112223333");
        client1.setPassword("encodedPass1");
        client1.setRole("CLIENT");
        client1.setPaymentType(PaymentType.CREDIT_CARD);

        client2 = new Client();
        client2.setEmail("client2@example.com");
        client2.setName("Client Two");
        client2.setPhone("4445556666");
        client2.setPassword("encodedPass2");
        client2.setRole("CLIENT");
        client2.setPaymentType(PaymentType.BANK_ACCOUNT);
    }

    @Test
    void getAllClients_ReturnsListOfClientResponseDtos() {
        when(clientRepository.findAll()).thenReturn(Arrays.asList(client1, client2));

        List<ClientResponseDto> result = clientService.getAllClients();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("client1@example.com", result.get(0).getEmail());
        assertEquals("Client One", result.get(0).getName());
        assertEquals("CREDIT_CARD", result.get(0).getPaymentType());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void getClientByEmail_Found_ReturnsClient() {
        when(clientRepository.findById("client1@example.com")).thenReturn(Optional.of(client1));

        Optional<Client> result = clientService.getClientByEmail("client1@example.com");

        assertTrue(result.isPresent());
        assertEquals("client1@example.com", result.get().getEmail());
        verify(clientRepository, times(1)).findById("client1@example.com");
    }

    @Test
    void getClientByEmail_NotFound_ReturnsEmptyOptional() {
        when(clientRepository.findById("nonexistent@example.com")).thenReturn(Optional.empty());

        Optional<Client> result = clientService.getClientByEmail("nonexistent@example.com");

        assertFalse(result.isPresent());
        verify(clientRepository, times(1)).findById("nonexistent@example.com");
    }

    @Test
    void createClient_Success() {
        Client newClient = new Client();
        newClient.setEmail("newclient@example.com");
        newClient.setPassword("rawPassword");
        newClient.setName("New Client");

        when(adminRepository.existsByEmail(newClient.getEmail())).thenReturn(false);
        when(clientRepository.existsByEmail(newClient.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(newClient.getPassword())).thenReturn("encodedNewPassword");
        when(clientRepository.save(any(Client.class))).thenReturn(newClient);

        Client createdClient = clientService.createClient(newClient);

        assertNotNull(createdClient);
        assertEquals("newclient@example.com", createdClient.getEmail());
        assertEquals("encodedNewPassword", createdClient.getPassword());
        assertEquals("CLIENT", createdClient.getRole());
        verify(adminRepository, times(1)).existsByEmail(newClient.getEmail());
        verify(clientRepository, times(1)).existsByEmail(newClient.getEmail());
        verify(passwordEncoder, times(1)).encode("rawPassword");
        verify(clientRepository, times(1)).save(newClient);
    }

    @Test
    void createClient_EmailExistsInAdmin_ThrowsException() {
        Client newClient = new Client();
        newClient.setEmail("admin@example.com"); // Email exists in admin repo

        when(adminRepository.existsByEmail(newClient.getEmail())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clientService.createClient(newClient);
        });

        assertEquals("Email is already in use by an admin", exception.getMessage());
        verify(adminRepository, times(1)).existsByEmail(newClient.getEmail());
        verify(clientRepository, never()).existsByEmail(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void createClient_EmailExistsInClient_ThrowsException() {
        Client newClient = new Client();
        newClient.setEmail("client1@example.com"); // Email exists in client repo

        when(adminRepository.existsByEmail(newClient.getEmail())).thenReturn(false);
        when(clientRepository.existsByEmail(newClient.getEmail())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            clientService.createClient(newClient);
        });

        assertEquals("Email already registered", exception.getMessage());
        verify(adminRepository, times(1)).existsByEmail(newClient.getEmail());
        verify(clientRepository, times(1)).existsByEmail(newClient.getEmail());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void updateClientPhone_Success() {
        String email = "client1@example.com";
        String newPhone = "9998887777";
        Client updatedClient = new Client();
        updatedClient.setEmail(email);
        updatedClient.setPhone(newPhone);

        when(adminRepository.existsByEmail(email)).thenReturn(false);
        when(clientRepository.findById(email)).thenReturn(Optional.of(client1));
        when(clientRepository.save(any(Client.class))).thenReturn(updatedClient);
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email);

        Optional<Client> result = clientService.updateClient(email, newPhone);

        assertTrue(result.isPresent());
        assertEquals(newPhone, result.get().getPhone());
        verify(adminRepository, times(1)).existsByEmail(email);
        verify(clientRepository, times(1)).findById(email);
        verify(clientRepository, times(1)).save(any(Client.class));
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email);
    }

    @Test
    void updateClientPhone_EmailExistsInAdmin_ThrowsException() {
        String email = "admin@example.com";
        String newPhone = "9998887777";

        when(adminRepository.existsByEmail(email)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clientService.updateClient(email, newPhone);
        });

        assertEquals("Email is already in use by an admin", exception.getMessage());
        verify(adminRepository, times(1)).existsByEmail(email);
        verify(clientRepository, never()).findById(anyString());
    }

    @Test
    void updateClient_Success() {
        String email = "client1@example.com";
        Client updatedDetails = new Client();
        updatedDetails.setName("New Name");
        updatedDetails.setPhone("9998887777");
        updatedDetails.setPaymentType(PaymentType.BANK_ACCOUNT);

        Client clientAfterUpdate = new Client();
        clientAfterUpdate.setEmail(email);
        clientAfterUpdate.setName("New Name");
        clientAfterUpdate.setPhone("9998887777");
        clientAfterUpdate.setPaymentType(PaymentType.BANK_ACCOUNT);

        when(adminRepository.existsByEmail(email)).thenReturn(false);
        when(clientRepository.findById(email)).thenReturn(Optional.of(client1));
        when(clientRepository.save(any(Client.class))).thenReturn(clientAfterUpdate);
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email);

        Optional<Client> result = clientService.updateClient(email, updatedDetails);

        assertTrue(result.isPresent());
        assertEquals("New Name", result.get().getName());
        assertEquals("9998887777", result.get().getPhone());
        assertEquals(PaymentType.BANK_ACCOUNT, result.get().getPaymentType());
        verify(adminRepository, times(1)).existsByEmail(email);
        verify(clientRepository, times(1)).findById(email);
        verify(clientRepository, times(1)).save(any(Client.class));
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email);
    }

    @Test
    void updateClient_EmailExistsInAdmin_ThrowsException() {
        String email = "admin@example.com";
        Client updatedDetails = new Client();

        when(adminRepository.existsByEmail(email)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clientService.updateClient(email, updatedDetails);
        });

        assertEquals("Email is already in use by an admin", exception.getMessage());
        verify(adminRepository, times(1)).existsByEmail(email);
        verify(clientRepository, never()).findById(anyString());
    }

    @Test
    void deleteClient_Success() {
        String email = "client1@example.com";
        when(clientRepository.findById(email)).thenReturn(Optional.of(client1));
        doNothing().when(clientRepository).delete(client1);
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email);

        boolean result = clientService.deleteClient(email);

        assertTrue(result);
        verify(clientRepository, times(1)).findById(email);
        verify(clientRepository, times(1)).delete(client1);
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email);
    }

    @Test
    void deleteClient_NotFound_ReturnsFalse() {
        String email = "nonexistent@example.com";
        when(clientRepository.findById(email)).thenReturn(Optional.empty());
        doNothing().when(tokenWhitelistRedisCacheClient).delete(email); // Added this line

        boolean result = clientService.deleteClient(email);

        assertFalse(result);
        verify(clientRepository, times(1)).findById(email);
        verify(clientRepository, never()).delete(any(Client.class));
        verify(tokenWhitelistRedisCacheClient, times(1)).delete(email); // Changed to times(1)
    }
}
