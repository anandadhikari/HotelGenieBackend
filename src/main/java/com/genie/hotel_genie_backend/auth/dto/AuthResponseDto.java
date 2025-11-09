package com.genie.hotel_genie_backend.auth.dto;

import lombok.Data;

@Data
public class AuthResponseDto {

    private String accessToken;
    private String role;

}
