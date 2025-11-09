package com.genie.hotel_genie_backend.auth.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponseDto {
        private boolean valid;
        private String username;

}
