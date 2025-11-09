package com.genie.hotel_genie_backend.payment.repository;

import com.genie.hotel_genie_backend.payment.model.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
}
