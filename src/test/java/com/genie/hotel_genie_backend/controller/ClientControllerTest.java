package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.config.JwtAuthenticationFilter;
import com.genie.hotel_genie_backend.dto.ClientResponseDto;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.PaymentType;
import com.genie.hotel_genie_backend.service.ClientService;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils; // Updated import
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@Import({JwtUtils.class, JwtAuthenticationFilter.class})
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;

    private Client createClient(String email) {
        Client client = new Client();
        client.setEmail(email);
        client.setName("Test Client");
        client.setPhone("1234567890");
        client.setPassword("password");
        client.setRole("CLIENT");
        client.setPaymentType(PaymentType.CREDIT_CARD);
        return client;
    }

    private ClientResponseDto createClientResponseDto(String email) {
        ClientResponseDto dto = new ClientResponseDto();
        dto.setEmail(email);
        dto.setName("Test Client");
        dto.setPhone("1234567890");
        dto.setPaymentType(PaymentType.CREDIT_CARD.name());
        return dto;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllClients_Success() throws Exception {
        List<ClientResponseDto> clients = Arrays.asList(createClientResponseDto("client1@example.com"), createClientResponseDto("client2@example.com"));
        when(clientService.getAllClients()).thenReturn(clients);

        mockMvc.perform(get("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("client1@example.example.com"));

        verify(clientService, times(1)).getAllClients();
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void getAllClients_AccessDenied() throws Exception {
        mockMvc.perform(get("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(clientService, never()).getAllClients();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getClientByEmail_Found() throws Exception {
        Client client = createClient("client1@example.com");
        when(clientService.getClientByEmail("client1@example.com")).thenReturn(Optional.of(client));

        mockMvc.perform(get("/api/clients/{email}", "client1@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client1@example.com"));

        verify(clientService, times(1)).getClientByEmail("client1@example.com");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getClientByEmail_NotFound() throws Exception {
        when(clientService.getClientByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/clients/{email}", "nonexistent@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(clientService, times(1)).getClientByEmail("nonexistent@example.com");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createClient_Success() throws Exception {
        Client client = createClient("newclient@example.com");
        when(clientService.createClient(any(Client.class))).thenReturn(client);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isOk())
                .andExpect(content().string("Client created successfully"));

        verify(clientService, times(1)).createClient(any(Client.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateClientPhone_Success() throws Exception {
        Client client = createClient("client1@example.com");
        client.setPhone("0987654321");
        when(clientService.updateClient(anyString(), anyString())).thenReturn(Optional.of(client));

        mockMvc.perform(put("/api/clients/{email}/{phone}", "client1@example.com", "0987654321")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Client phone number updated successfully"));

        verify(clientService, times(1)).updateClient("client1@example.com", "0987654321"); // Corrected email
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateClient_Success() throws Exception {
        Client client = createClient("client1@example.com");
        client.setName("Updated Name");
        when(clientService.updateClient(anyString(), any(Client.class))).thenReturn(Optional.of(client));

        mockMvc.perform(put("/api/clients/{email}", "client1@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isOk())
                .andExpect(content().string("Client updated successfully"));

        verify(clientService, times(1)).updateClient(anyString(), any(Client.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteClient_Success() throws Exception {
        when(clientService.deleteClient("client1@example.com")).thenReturn(true);

        mockMvc.perform(delete("/api/clients/{email}", "client1@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(clientService, times(1)).deleteClient("client1@example.com");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteClient_NotFound() throws Exception {
        when(clientService.deleteClient("nonexistent@example.com")).thenReturn(false);

        mockMvc.perform(delete("/api/clients/{email}", "nonexistent@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(clientService, times(1)).deleteClient("nonexistent@example.com");
    }
}
