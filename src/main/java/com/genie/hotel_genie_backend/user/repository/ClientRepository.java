package com.genie.hotel_genie_backend.user.repository;

import com.genie.hotel_genie_backend.user.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, String> {

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

}