package com.genie.hotel_genie_backend.user.service;

import com.genie.hotel_genie_backend.user.dto.AccountResponseDto;
import com.genie.hotel_genie_backend.user.dto.AccountUpdateDto;
import com.genie.hotel_genie_backend.payment.dto.PaymentDetailsDto;

public interface AccountService {
    AccountResponseDto getAccountDetails(String email);
    AccountResponseDto updateAccount(String email, AccountUpdateDto accountUpdateDto);
    void updatePaymentDetails(String email, PaymentDetailsDto paymentDetailsDto);
    void deleteAccount(String email);
}