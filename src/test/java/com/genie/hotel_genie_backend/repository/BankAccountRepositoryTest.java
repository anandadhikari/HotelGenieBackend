package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.BankAccount;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.PaymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class BankAccountRepositoryTest {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Client client;
    private BankAccount bankAccount;

    private final String CLIENT_EMAIL = "client@example.com";

    @BeforeEach
    void setUp() {
        entityManager.clear();
        entityManager.flush();

        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setName("Test Client");
        client.setPassword("pass");
        client.setRole("CLIENT");
        client.setPaymentType(PaymentType.BANK_ACCOUNT);
        entityManager.persist(client);

        bankAccount = new BankAccount();
        bankAccount.setEmail(CLIENT_EMAIL);
        bankAccount.setBank("Test Bank");
        bankAccount.setAccountnumber("123456789");
        bankAccount.setRoutingnumber("987654321");
        bankAccount.setClient(client);
        entityManager.persist(bankAccount);
        entityManager.flush();
    }

    @Test
    void findById_Found_ReturnsBankAccount() {
        Optional<BankAccount> foundAccount = bankAccountRepository.findById(CLIENT_EMAIL);
        assertTrue(foundAccount.isPresent());
        assertEquals(CLIENT_EMAIL, foundAccount.get().getEmail());
        assertEquals("Test Bank", foundAccount.get().getBank());
    }

    @Test
    void findById_NotFound_ReturnsEmptyOptional() {
        Optional<BankAccount> foundAccount = bankAccountRepository.findById("nonexistent@example.com");
        assertFalse(foundAccount.isPresent());
    }

    @Test
    void save_PersistsBankAccount() {
        Client newClient = new Client();
        newClient.setEmail("newclient@example.com");
        newClient.setName("New Client");
        newClient.setPassword("newpass");
        newClient.setRole("CLIENT");
        newClient.setPaymentType(PaymentType.BANK_ACCOUNT);
        entityManager.persist(newClient);

        BankAccount newBankAccount = new BankAccount();
        newBankAccount.setEmail("newclient@example.com");
        newBankAccount.setBank("New Bank");
        newBankAccount.setAccountnumber("999888777");
        newBankAccount.setRoutingnumber("111222333");
        newBankAccount.setClient(newClient);

        BankAccount savedAccount = bankAccountRepository.save(newBankAccount);
        entityManager.flush();

        assertNotNull(savedAccount.getEmail());
        assertEquals("New Bank", savedAccount.getBank());
        Optional<BankAccount> found = bankAccountRepository.findById("newclient@example.com");
        assertTrue(found.isPresent());
    }

    @Test
    void delete_RemovesBankAccount() {
        assertTrue(bankAccountRepository.existsById(CLIENT_EMAIL));
        bankAccountRepository.delete(bankAccount);
        entityManager.flush();

        assertFalse(bankAccountRepository.existsById(CLIENT_EMAIL));
    }
}
