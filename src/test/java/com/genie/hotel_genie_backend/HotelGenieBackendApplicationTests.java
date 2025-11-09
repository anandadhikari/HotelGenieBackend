package com.genie.hotel_genie_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HotelGenieBackendApplicationTests {

    @Test
    void contextLoads() {
        // This test simply checks if the Spring application context loads successfully.
        // If it loads without throwing exceptions, the basic setup is correct.
    }
}
