package com.genie.hotel_genie_backend.repository;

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
class ClientRepositoryTest {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Client client1;
    private Client client2;

    @BeforeEach
    void setUp() {
        entityManager.clear();
        entityManager.flush();

        client1 = new Client();
        client1.setEmail("client1@example.com");
        client1.setName("Client One");
        client1.setPassword("pass1");
        client1.setRole("CLIENT");
        client1.setPhone("1112223333");
        client1.setPaymentType(PaymentType.CREDIT_CARD);

        client2 = new Client();
        client2.setEmail("client2@example.com");
        client2.setName("Client Two");
        client2.setPassword("pass2");
        client2.setRole("CLIENT");
        client2.setPhone("4445556666");
        client2.setPaymentType(PaymentType.BANK_ACCOUNT);

        entityManager.persist(client1);
        entityManager.persist(client2);
        entityManager.flush();
    }

    @Test
    void findByEmail_ReturnsClient_WhenClientExists() {
        Optional<Client> foundClient = clientRepository.findByEmail("client1@example.com");
        assertTrue(foundClient.isPresent());
        assertEquals("Client One", foundClient.get().getName());
    }

    @Test
    void findByEmail_ReturnsEmptyOptional_WhenClientDoesNotExist() {
        Optional<Client> foundClient = clientRepository.findByEmail("nonexistent@example.com");
        assertFalse(foundClient.isPresent());
    }

    @Test
    void existsByEmail_ReturnsTrue_WhenClientExists() {
        assertTrue(clientRepository.existsByEmail("client1@example.com"));
    }

    @Test
    void existsByEmail_ReturnsFalse_WhenClientDoesNotExist() {
        assertFalse(clientRepository.existsByEmail("nonexistent@example.com"));
    }

    @Test
    void save_PersistsClient() {
        Client newClient = new Client();
        newClient.setEmail("newclient@example.com");
        newClient.setName("New Client");
        newClient.setPassword("newpass");
        newClient.setRole("CLIENT");
        newClient.setPhone("7778889999");
        newClient.setPaymentType(PaymentType.CREDIT_CARD);

        Client savedClient = clientRepository.save(newClient);
        entityManager.flush();

        assertNotNull(savedClient.getEmail());
        assertEquals("New Client", savedClient.getName());
        assertTrue(clientRepository.existsByEmail("newclient@example.com"));
    }

    @Test
    void delete_RemovesClient() {
        assertTrue(clientRepository.existsByEmail("client1@example.com"));
        clientRepository.delete(client1);
        entityManager.flush();

        assertFalse(clientRepository.existsByEmail("client1@example.com"));
    }
}
