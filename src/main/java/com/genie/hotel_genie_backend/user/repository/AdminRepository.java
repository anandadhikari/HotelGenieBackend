package com.genie.hotel_genie_backend.user.repository;

import com.genie.hotel_genie_backend.user.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, String> {

    boolean existsByEmail(String email);

    Optional<Admin> findByEmail(String email);
}
