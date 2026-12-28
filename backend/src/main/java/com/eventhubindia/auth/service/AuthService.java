package com.eventhubindia.auth.service;

import com.eventhubindia.auth.dto.AuthResponse;
import com.eventhubindia.auth.dto.LoginRequest;
import com.eventhubindia.auth.dto.RegisterRequest;
import com.eventhubindia.auth.entity.RefreshToken;
import com.eventhubindia.auth.repository.RefreshTokenRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.InvalidCredentialsException;
import com.eventhubindia.common.security.JwtTokenProvider;
import com.eventhubindia.user.entity.Role;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.RoleRepository;
import com.eventhubindia.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    private static final Set<String> SELF_REGISTERABLE_ROLES = Set.of(Role.CUSTOMER, Role.VENDOR);

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessRuleException("An account with this phone number already exists");
        }

        String requestedRole = (request.getRole() == null || request.getRole().isBlank())
                ? Role.CUSTOMER
                : request.getRole().toUpperCase();

        if (!SELF_REGISTERABLE_ROLES.contains(requestedRole)) {
            throw new BusinessRuleException("Cannot self-register as " + requestedRole);
        }

        Role role = roleRepository.findByName(requestedRole)
                .orElseThrow(() -> new IllegalStateException("Role not seeded: " + requestedRole));

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .authProvider(User.AuthProvider.LOCAL)
                .status(User.UserStatus.ACTIVE)
                .roles(Set.of(role))
                .build();

        user = userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new InvalidCredentialsException("Account is not active. Contact support.");
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenJwt) {
        if (!jwtTokenProvider.isValid(refreshTokenJwt)) {
            throw new InvalidCredentialsException("Invalid or expired refresh token");
        }

        Claims claims = jwtTokenProvider.parseClaims(refreshTokenJwt);
        if (!"REFRESH".equals(claims.get("type", String.class))) {
            throw new InvalidCredentialsException("Token is not a refresh token");
        }

        String tokenHash = hashToken(refreshTokenJwt);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidCredentialsException("Refresh token not recognized (already used or logged out)"));

        if (stored.isRevoked() || stored.isExpired()) {
            throw new InvalidCredentialsException("Refresh token is no longer valid, please log in again");
        }

        // Rotate: revoke the used refresh token and issue a fresh pair.
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        User user = stored.getUser();
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshTokenJwt) {
        String tokenHash = hashToken(refreshTokenJwt);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    private AuthResponse issueTokens(User user) {
        List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleNames);
        String refreshTokenJwt = jwtTokenProvider.generateRefreshToken(user.getId());

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(user)
                .tokenHash(hashToken(refreshTokenJwt))
                .expiresAt(OffsetDateTime.now(ZoneOffset.UTC).plusNanos(jwtTokenProvider.getRefreshTokenExpiryMs() * 1_000_000))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(roleNames)
                .accessToken(accessToken)
                .refreshToken(refreshTokenJwt)
                .expiresInMs(900000)
                .build();
    }

    /** Refresh tokens are stored hashed (SHA-256), never in plaintext, in case the DB is ever compromised. */
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
