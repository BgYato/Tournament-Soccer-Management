package com.bgyato.tournament_soccer.services.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.config.AppProperties;
import com.bgyato.tournament_soccer.exceptions.commons.BadCredentialsException;
import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidTokenException;
import com.bgyato.tournament_soccer.models.dto.auth.AuthResponseDTO;
import com.bgyato.tournament_soccer.models.dto.auth.LoginRequestDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.bgyato.tournament_soccer.models.entities.RefreshTokenEntity;
import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.repositories.IRefreshTokenRepository;
import com.bgyato.tournament_soccer.repositories.IUserRepository;
import com.bgyato.tournament_soccer.services.interfaces.IAuthService;
import com.bgyato.tournament_soccer.services.interfaces.IJwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private static final String INVALID_CREDENTIALS = "Correo o contraseña incorrectos.";
    private static final String INVALID_REFRESH = "La sesión no es válida o expiró. Inicia sesión de nuevo.";

    private final SecureRandom secureRandom = new SecureRandom();

    private final IUserRepository userRepository;
    private final IRefreshTokenRepository refreshTokenRepository;
    private final IJwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    /** Hash compared when the email does not exist, so both paths take similar time. */
    private volatile String dummyHash;

    @Override
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        UserEntity user = userRepository.findByEmailIgnoreCase(request.getEmail().trim()).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash();
        boolean passwordOk = passwordEncoder.matches(request.getPassword(), hash);
        if (user == null || !passwordOk || !user.isActive()) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }
        return issueTokens(user);
    }

    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthResponseDTO refresh(String refreshToken) {
        RefreshTokenEntity stored = refreshTokenRepository.findByTokenHash(hash(refreshToken))
                .orElseThrow(() -> new InvalidTokenException(INVALID_REFRESH));
        UserEntity user = stored.getUser();
        if (stored.isRevoked()) {
            // A revoked token being reused means it may have been stolen: end every session of that user.
            log.warn("Reuse of revoked refresh token for user {}. Revoking all sessions.", user.getId());
            refreshTokenRepository.revokeAllByUserId(user.getId());
            throw new InvalidTokenException(INVALID_REFRESH);
        }
        if (stored.isExpired() || !user.isActive()) {
            stored.setRevoked(true);
            throw new InvalidTokenException(INVALID_REFRESH);
        }
        stored.setRevoked(true);
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(hash(refreshToken)).ifPresent(t -> t.setRevoked(true));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponseDTO::from)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));
    }

    private AuthResponseDTO issueTokens(UserEntity user) {
        byte[] raw = new byte[32];
        secureRandom.nextBytes(raw);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        refreshTokenRepository.save(RefreshTokenEntity.builder()
                .user(user)
                .tokenHash(hash(refreshToken))
                .expiresAt(Instant.now().plus(properties.jwt().refreshTtl()))
                .build());
        return AuthResponseDTO.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenTtlSeconds())
                .user(UserResponseDTO.from(user))
                .build();
    }

    private String dummyHash() {
        if (dummyHash == null) {
            dummyHash = passwordEncoder.encode("dummy-password-for-timing");
        }
        return dummyHash;
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
