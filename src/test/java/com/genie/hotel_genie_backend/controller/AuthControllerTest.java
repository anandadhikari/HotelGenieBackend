package com.genie.hotel_genie_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genie.hotel_genie_backend.dto.LoginDto;
import com.genie.hotel_genie_backend.entity.Admin;
import com.genie.hotel_genie_backend.entity.Client;
import com.genie.hotel_genie_backend.service.AuthService;
import com.genie.hotel_genie_backend.service.UserService;
import com.genie.hotel_genie_backend.utils.JwtUtils;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient; // Updated import
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private TokenWhitelistRedisCacheClient redisCacheClient;

    @BeforeEach
    void setUp() {
        // Clear security context before each test
        SecurityContextHolder.clearContext();
    }
}
