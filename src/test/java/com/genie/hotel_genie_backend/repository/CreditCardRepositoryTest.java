package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.entity.CreditCard;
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
class CreditCardRepositoryTest {

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Client client;
    private CreditCard creditCard;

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
        client.setPaymentType(PaymentType.CREDIT_CARD);
        entityManager.persist(client);

        creditCard = new CreditCard();
        creditCard.setEmail(CLIENT_EMAIL);
        creditCard.setHoldername("Test Holder");
        creditCard.setCardnumber("1111222233334444");
        creditCard.setType("VISA");
        creditCard.setClient(client);
        entityManager.persist(creditCard);
        entityManager.flush();
    }

    @Test
    void findById_Found_ReturnsCreditCard() {
        Optional<CreditCard> foundCard = creditCardRepository.findById(CLIENT_EMAIL);
        assertTrue(foundCard.isPresent());
        assertEquals(CLIENT_EMAIL, foundCard.get().getEmail());
        assertEquals("Test Holder", foundCard.get().getHoldername());
    }

    @Test
    void findById_NotFound_ReturnsEmptyOptional() {
        Optional<CreditCard> foundCard = creditCardRepository.findById("nonexistent@example.com");
        assertFalse(foundCard.isPresent());
    }

    @Test
    void save_PersistsCreditCard() {
        Client newClient = new Client();
        newClient.setEmail("newclient@example.com");
        newClient.setName("New Client");
        newClient.setPassword("newpass");
        newClient.setRole("CLIENT");
        newClient.setPaymentType(PaymentType.CREDIT_CARD);
        entityManager.persist(newClient);

        CreditCard newCreditCard = new CreditCard();
        newCreditCard.setEmail("newclient@example.com");
        newCreditCard.setHoldername("New Holder");
        newCreditCard.setCardnumber("5555666677778888");
        newCreditCard.setType("MasterCard");
        newCreditCard.setClient(newClient);

        CreditCard savedCard = creditCardRepository.save(newCreditCard);
        entityManager.flush();

        assertNotNull(savedCard.getEmail());
        assertEquals("New Holder", savedCard.getHoldername());
        Optional<CreditCard> found = creditCardRepository.findById("newclient@example.com");
        assertTrue(found.isPresent());
    }

    @Test
    void delete_RemovesCreditCard() {
        assertTrue(creditCardRepository.existsById(CLIENT_EMAIL));
        creditCardRepository.delete(creditCard);
        entityManager.flush();

        assertFalse(creditCardRepository.existsById(CLIENT_EMAIL));
    }
}
