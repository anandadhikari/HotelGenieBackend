package com.genie.hotel_genie_backend.auth.service;

import com.genie.hotel_genie_backend.auth.dto.LoginDto;

public interface AuthService {

    String login(LoginDto loginDto);
}
