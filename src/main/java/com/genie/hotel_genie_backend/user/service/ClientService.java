package com.genie.hotel_genie_backend.user.service;

import com.genie.hotel_genie_backend.user.dto.ClientResponseDto;
import com.genie.hotel_genie_backend.user.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    List<ClientResponseDto> getAllClients();
    Optional<Client> getClientByEmail(String email);
    Client createClient(Client client);
    Optional<Client> updateClient(String email, String phone);
    Optional<Client> updateClient(String email, Client updatedClient);
    boolean deleteClient(String email);
}