package com.eventhubindia.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private UUID userId;
    private String fullName;
    private String email;
    private List<String> roles;
    private String accessToken;
    private String refreshToken;
    private long expiresInMs;
}
