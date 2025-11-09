package com.genie.hotel_genie_backend.service;

import com.genie.hotel_genie_backend.dto.LoginDto;
import com.genie.hotel_genie_backend.utils.AuthUtils;
import com.genie.hotel_genie_backend.utils.JwtUtils;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient; // Updated import
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtTokenProvider;

    @Mock
    private TokenWhitelistRedisCacheClient tokenWhitelistRedisCacheClient;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginDto loginDto;
    private Authentication authentication;
    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_PASSWORD = "password";
    private final String TEST_ROLE = "CLIENT";
    private final String GENERATED_TOKEN = "mocked.jwt.token";

    @BeforeEach
    void setUp() {
        loginDto = new LoginDto();
        loginDto.setEmail(TEST_EMAIL);
        loginDto.setPassword(TEST_PASSWORD);

        // Mock Authentication object
        authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(TEST_EMAIL);
        Collection<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + TEST_ROLE));
        lenient().doReturn(authorities).when(authentication).getAuthorities(); // Changed to lenient().doReturn()
        
        // Clear SecurityContextHolder before each test
        SecurityContextHolder.clearContext();
    }
}
