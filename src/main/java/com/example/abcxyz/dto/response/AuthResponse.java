package com.example.abcxyz.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class AuthResponse {

    private String accessToken;

    private String refreshToken;

    private String tokenType;
}
