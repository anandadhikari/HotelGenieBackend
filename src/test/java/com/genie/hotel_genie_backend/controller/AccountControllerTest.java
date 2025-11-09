package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.config.JwtAuthenticationFilter;
import com.genie.hotel_genie_backend.dto.AccountResponseDto;
import com.genie.hotel_genie_backend.dto.AccountUpdateDto;
import com.genie.hotel_genie_backend.dto.PaymentDetailsDto;
import com.genie.hotel_genie_backend.service.AccountService;
import com.genie.hotel_genie_backend.utils.AuthUtils;
import com.genie.hotel_genie_backend.shared.utils.JwtUtils; // Updated import
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import({JwtUtils.class, JwtAuthenticationFilter.class})
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    private final String TEST_EMAIL = "test@example.com";

    private MockedStatic<AuthUtils> mockedAuthUtils;

    @BeforeEach
    void setUp() {
        mockedAuthUtils = mockStatic(AuthUtils.class);
        mockedAuthUtils.when(AuthUtils::getAuthenticatedEmail).thenReturn(TEST_EMAIL);
    }

    @AfterEach
    void tearDown() {
        mockedAuthUtils.close();
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void getAccountDetails_Success() throws Exception {
        AccountResponseDto responseDto = new AccountResponseDto("Test User", TEST_EMAIL, "1234567890", "CREDIT_CARD", "Test Holder", "1234", "VISA", null, null, null);
        when(accountService.getAccountDetails(TEST_EMAIL)).thenReturn(responseDto);

        mockMvc.perform(get("/api/account")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.name").value("Test User"));

        verify(accountService, times(1)).getAccountDetails(TEST_EMAIL);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void getAccountDetails_NotFound() throws Exception {
        when(accountService.getAccountDetails(TEST_EMAIL)).thenThrow(new IllegalArgumentException("Account not found"));

        mockMvc.perform(get("/api/account")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError()) // IllegalArgumentException maps to 500 by default
                .andExpect(jsonPath("$.message").value("Account not found"));

        verify(accountService, times(1)).getAccountDetails(TEST_EMAIL);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void updateAccount_Success() throws Exception {
        AccountUpdateDto updateDto = new AccountUpdateDto("Updated Name", "0987654321", "BANK_ACCOUNT");
        AccountResponseDto responseDto = new AccountResponseDto("Updated Name", TEST_EMAIL, "0987654321", "BANK_ACCOUNT", null, null, null, "Bank A", "123", "456");
        when(accountService.updateAccount(TEST_EMAIL, updateDto)).thenReturn(responseDto);

        mockMvc.perform(put("/api/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.paymentType").value("BANK_ACCOUNT"));

        verify(accountService, times(1)).updateAccount(TEST_EMAIL, updateDto);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void updateAccount_InvalidPaymentType() throws Exception {
        AccountUpdateDto updateDto = new AccountUpdateDto("Updated Name", "0987654321", "INVALID_TYPE");
        when(accountService.updateAccount(TEST_EMAIL, updateDto)).thenThrow(new IllegalArgumentException("Payment type is required."));

        mockMvc.perform(put("/api/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Payment type is required."));

        verify(accountService, times(1)).updateAccount(TEST_EMAIL, updateDto);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void updatePaymentDetails_Success() throws Exception {
        PaymentDetailsDto paymentDetailsDto = new PaymentDetailsDto("CREDIT_CARD", "New Holder", "5555", "MasterCard", null, null, null);
        doNothing().when(accountService).updatePaymentDetails(TEST_EMAIL, paymentDetailsDto);

        mockMvc.perform(put("/api/account/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentDetailsDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Payment details updated successfully"));

        verify(accountService, times(1)).updatePaymentDetails(TEST_EMAIL, paymentDetailsDto);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void deleteAccount_Success() throws Exception {
        doNothing().when(accountService).deleteAccount(TEST_EMAIL);

        mockMvc.perform(delete("/api/account")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Account deleted successfully"));

        verify(accountService, times(1)).deleteAccount(TEST_EMAIL);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void deleteAccount_NotFound() throws Exception {
        doThrow(new IllegalArgumentException("Account not found")).when(accountService).deleteAccount(TEST_EMAIL);

        mockMvc.perform(delete("/api/account")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Account not found"));

        verify(accountService, times(1)).deleteAccount(TEST_EMAIL);
    }
}
