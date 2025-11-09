package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.dto.AccountResponseDto;
import com.genie.hotel_genie_backend.dto.AccountUpdateDto;
import com.genie.hotel_genie_backend.dto.PaymentDetailsDto;
import com.genie.hotel_genie_backend.entity.*;
import com.genie.hotel_genie_backend.entity.*;
import com.genie.hotel_genie_backend.repository.AdminRepository;
import com.genie.hotel_genie_backend.repository.BankAccountRepository;
import com.genie.hotel_genie_backend.repository.ClientRepository;
import com.genie.hotel_genie_backend.repository.CreditCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private CreditCardRepository creditCardRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private AccountService accountService;

    private Client client;
    private Admin admin;
    private CreditCard creditCard;
    private BankAccount bankAccount;

    private final String CLIENT_EMAIL = "client@example.com";
    private final String ADMIN_EMAIL = "admin@example.com";

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setName("Client Name");
        client.setPhone("1234567890");
        client.setPaymentType(PaymentType.CREDIT_CARD);

        admin = new Admin();
        admin.setEmail(ADMIN_EMAIL);
        admin.setName("Admin Name");
        admin.setPhone("0987654321");

        creditCard = new CreditCard();
        creditCard.setEmail(CLIENT_EMAIL);
        creditCard.setHoldername("Test Holder");
        creditCard.setCardnumber("1111222233334444");
        creditCard.setType("VISA");
        creditCard.setClient(client);

        bankAccount = new BankAccount();
        bankAccount.setEmail(CLIENT_EMAIL);
        bankAccount.setBank("SomeBank");
        bankAccount.setAccountnumber("ACC12345");
        bankAccount.setRoutingnumber("ROUT987");
        bankAccount.setClient(client);
    }

    @Test
    void getAccountDetails_ClientWithCreditCard_Success() {
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        lenient().when(adminRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.empty());
        lenient().when(creditCardRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(creditCard));

        AccountResponseDto result = accountService.getAccountDetails(CLIENT_EMAIL);

        assertNotNull(result);
        assertEquals(CLIENT_EMAIL, result.getEmail());
        assertEquals("Client Name", result.getName());
        assertEquals("CREDIT_CARD", result.getPaymentType());
        assertEquals("Test Holder", result.getHoldername()); // Changed this assertion
        assertEquals("1111222233334444", result.getCardnumber());
        assertEquals("VISA", result.getCardType());
        assertNull(result.getBank());
        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
        verify(creditCardRepository, times(1)).findById(CLIENT_EMAIL);
    }

    @Test
    void getAccountDetails_ClientWithBankAccount_Success() {
        client.setPaymentType(PaymentType.BANK_ACCOUNT);
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        lenient().when(adminRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.empty());
        lenient().when(bankAccountRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(bankAccount));

        AccountResponseDto result = accountService.getAccountDetails(CLIENT_EMAIL);

        assertNotNull(result);
        assertEquals(CLIENT_EMAIL, result.getEmail());
        assertEquals("Client Name", result.getName());
        assertEquals("BANK_ACCOUNT", result.getPaymentType());
        assertEquals("SomeBank", result.getBank());
        assertEquals("ACC12345", result.getAccountnumber());
        assertEquals("ROUT987", result.getRoutingnumber());
        assertNull(result.getHoldername());
        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
        verify(bankAccountRepository, times(1)).findById(CLIENT_EMAIL);
    }

    @Test
    void getAccountDetails_Admin_Success() {
        when(clientRepository.findById(ADMIN_EMAIL)).thenReturn(Optional.empty());
        when(adminRepository.findById(ADMIN_EMAIL)).thenReturn(Optional.of(admin));

        AccountResponseDto result = accountService.getAccountDetails(ADMIN_EMAIL);

        assertNotNull(result);
        assertEquals(ADMIN_EMAIL, result.getEmail());
        assertEquals("Admin Name", result.getName());
        assertEquals("0987654321", result.getPhone());
        assertNull(result.getPaymentType());
        verify(clientRepository, times(1)).findById(ADMIN_EMAIL);
        verify(adminRepository, times(1)).findById(ADMIN_EMAIL);
    }

    @Test
    void getAccountDetails_UserNotFound_ThrowsException() {
        when(clientRepository.findById(anyString())).thenReturn(Optional.empty());
        when(adminRepository.findById(anyString())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.getAccountDetails("nonexistent@example.com");
        });

        assertEquals("Account not found for email: nonexistent@example.com", exception.getMessage());
    }

    @Test
    void updateAccount_Admin_Success() {
        AccountUpdateDto updateDto = new AccountUpdateDto("Updated Admin Name", "1112223333", null);
        Admin updatedAdmin = new Admin();
        updatedAdmin.setEmail(ADMIN_EMAIL);
        updatedAdmin.setName("Updated Admin Name");
        updatedAdmin.setPhone("1112223333");

        when(clientRepository.findById(ADMIN_EMAIL)).thenReturn(Optional.empty());
        when(adminRepository.findById(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
        when(adminRepository.save(any(Admin.class))).thenReturn(updatedAdmin);

        AccountResponseDto result = accountService.updateAccount(ADMIN_EMAIL, updateDto);

        assertNotNull(result);
        assertEquals("Updated Admin Name", result.getName());
        assertEquals("1112223333", result.getPhone());
        assertNull(result.getPaymentType());
        verify(clientRepository, times(1)).findById(ADMIN_EMAIL);
        verify(adminRepository, times(1)).findById(ADMIN_EMAIL);
        verify(adminRepository, times(1)).save(any(Admin.class));
    }

    @Test
    void updateAccount_UserNotFound_ThrowsException() {
        AccountUpdateDto updateDto = new AccountUpdateDto("Name", "Phone", "CREDIT_CARD");
        when(clientRepository.findById(anyString())).thenReturn(Optional.empty());
        when(adminRepository.findById(anyString())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.updateAccount("nonexistent@example.com", updateDto);
        });

        assertEquals("User not found for email: nonexistent@example.com", exception.getMessage());
    }

    @Test
    void updatePaymentDetails_CreditCard_Success() {
        PaymentDetailsDto paymentDetailsDto = new PaymentDetailsDto("CREDIT_CARD", "New Holder", "5555", "MasterCard", null, null, null);
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(creditCardRepository.save(any(CreditCard.class))).thenReturn(creditCard);

        accountService.updatePaymentDetails(CLIENT_EMAIL, paymentDetailsDto);

        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
        verify(creditCardRepository, times(1)).save(any(CreditCard.class));
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }

    @Test
    void updatePaymentDetails_BankAccount_Success() {
        PaymentDetailsDto paymentDetailsDto = new PaymentDetailsDto("BANK_ACCOUNT", null, null, null, "NewBank", "ACC999", "ROUT000");
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(bankAccount);

        accountService.updatePaymentDetails(CLIENT_EMAIL, paymentDetailsDto);

        verify(clientRepository, times(1)).findById(CLIENT_EMAIL);
        verify(bankAccountRepository, times(1)).save(any(BankAccount.class));
        verify(creditCardRepository, never()).save(any(CreditCard.class));
    }

    @Test
    void updatePaymentDetails_ClientNotFound_ThrowsException() {
        PaymentDetailsDto paymentDetailsDto = new PaymentDetailsDto("CREDIT_CARD", "New Holder", "5555", "MasterCard", null, null, null);
        when(clientRepository.findById(CLIENT_EMAIL)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.updatePaymentDetails(CLIENT_EMAIL, paymentDetailsDto);
        });

        assertEquals("Client not found for email: client@example.com", exception.getMessage());
    }

    @Test
    void deleteAccount_Success() {
        when(clientRepository.existsById(CLIENT_EMAIL)).thenReturn(true);
        doNothing().when(creditCardRepository).deleteById(CLIENT_EMAIL);
        doNothing().when(bankAccountRepository).deleteById(CLIENT_EMAIL);
        doNothing().when(clientRepository).deleteById(CLIENT_EMAIL);

        accountService.deleteAccount(CLIENT_EMAIL);

        verify(clientRepository, times(1)).existsById(CLIENT_EMAIL);
        verify(creditCardRepository, times(1)).deleteById(CLIENT_EMAIL);
        verify(bankAccountRepository, times(1)).deleteById(CLIENT_EMAIL);
        verify(clientRepository, times(1)).deleteById(CLIENT_EMAIL);
    }

    @Test
    void deleteAccount_NotFound_ThrowsException() {
        when(clientRepository.existsById(CLIENT_EMAIL)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.deleteAccount(CLIENT_EMAIL);
        });

        assertEquals("Account not found for email: client@example.com", exception.getMessage());
        verify(clientRepository, times(1)).existsById(CLIENT_EMAIL);
        verify(creditCardRepository, never()).deleteById(anyString());
        verify(bankAccountRepository, never()).deleteById(anyString());
        verify(clientRepository, never()).deleteById(anyString());
    }
}
