package com.genie.hotel_genie_backend.payment.repository;

import com.genie.hotel_genie_backend.payment.model.CreditCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditCardRepository extends JpaRepository<CreditCard, String> {
}