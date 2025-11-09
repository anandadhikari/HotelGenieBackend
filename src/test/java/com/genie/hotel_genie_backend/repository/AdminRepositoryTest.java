package com.genie.hotel_genie_backend.repository;

import com.genie.hotel_genie_backend.entity.Admin;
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
class AdminRepositoryTest {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Admin admin1;
    private Admin admin2;

    @BeforeEach
    void setUp() {
        entityManager.clear();
        entityManager.flush();

        admin1 = new Admin();
        admin1.setEmail("admin1@example.com");
        admin1.setName("Admin One");
        admin1.setPassword("pass1");
        admin1.setRole("ADMIN");
        admin1.setPhone("1112223333");

        admin2 = new Admin();
        admin2.setEmail("admin2@example.com");
        admin2.setName("Admin Two");
        admin2.setPassword("pass2");
        admin2.setRole("ADMIN");
        admin2.setPhone("4445556666");

        entityManager.persist(admin1);
        entityManager.persist(admin2);
        entityManager.flush();
    }

    @Test
    void existsByEmail_ReturnsTrue_WhenAdminExists() {
        assertTrue(adminRepository.existsByEmail("admin1@example.com"));
    }

    @Test
    void existsByEmail_ReturnsFalse_WhenAdminDoesNotExist() {
        assertFalse(adminRepository.existsByEmail("nonexistent@example.com"));
    }

    @Test
    void findByEmail_ReturnsAdmin_WhenAdminExists() {
        Optional<Admin> foundAdmin = adminRepository.findByEmail("admin1@example.com");
        assertTrue(foundAdmin.isPresent());
        assertEquals("Admin One", foundAdmin.get().getName());
    }

    @Test
    void findByEmail_ReturnsEmptyOptional_WhenAdminDoesNotExist() {
        Optional<Admin> foundAdmin = adminRepository.findByEmail("nonexistent@example.com");
        assertFalse(foundAdmin.isPresent());
    }

    @Test
    void save_PersistsAdmin() {
        Admin newAdmin = new Admin();
        newAdmin.setEmail("newadmin@example.com");
        newAdmin.setName("New Admin");
        newAdmin.setPassword("newpass");
        newAdmin.setRole("ADMIN");
        newAdmin.setPhone("7778889999");

        Admin savedAdmin = adminRepository.save(newAdmin);
        entityManager.flush(); // Ensure it's written to DB

        assertNotNull(savedAdmin.getEmail());
        assertEquals("New Admin", savedAdmin.getName());
        assertTrue(adminRepository.existsByEmail("newadmin@example.com"));
    }

    @Test
    void delete_RemovesAdmin() {
        assertTrue(adminRepository.existsByEmail("admin1@example.com"));
        adminRepository.delete(admin1);
        entityManager.flush();

        assertFalse(adminRepository.existsByEmail("admin1@example.com"));
    }
}
