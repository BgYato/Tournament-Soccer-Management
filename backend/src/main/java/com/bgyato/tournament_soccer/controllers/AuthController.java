package com.bgyato.tournament_soccer.controllers;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.commons.constants.security.SecurityConstants;
import com.bgyato.tournament_soccer.config.AppProperties;
import com.bgyato.tournament_soccer.exceptions.ErrorInfo;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidTokenException;
import com.bgyato.tournament_soccer.models.dto.auth.AuthResponseDTO;
import com.bgyato.tournament_soccer.models.dto.auth.LoginRequestDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * The access token travels in the JSON body (kept in memory by the SPA); the refresh token only
 * in an httpOnly, SameSite=Strict cookie scoped to /api/auth, so page scripts can never read it.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;
    private final AppProperties properties;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return withRefreshCookie(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(
            @CookieValue(name = SecurityConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidTokenException("No hay una sesión activa.");
        }
        try {
            return withRefreshCookie(authService.refresh(refreshToken));
        } catch (InvalidTokenException ex) {
            // Clear the dead cookie so the browser stops sending it.
            throw new CookieClearingInvalidTokenException(ex.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = SecurityConstants.REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO)).build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(authService.getCurrentUser(AuthenticatedUser.from(jwt).id()));
    }

    @ExceptionHandler(CookieClearingInvalidTokenException.class)
    public ResponseEntity<ErrorInfo> handleInvalidRefresh(CookieClearingInvalidTokenException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO))
                .body(ErrorInfo.builder()
                        .code("3001")
                        .timestamp(String.valueOf(LocalDateTime.now()))
                        .description(ex.getMessage())
                        .exception(InvalidTokenException.class.getSimpleName())
                        .build());
    }

    private ResponseEntity<AuthResponseDTO> withRefreshCookie(AuthResponseDTO auth) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(auth.getRefreshToken(), properties.jwt().refreshTtl()))
                .body(auth);
    }

    private String cookie(String value, Duration maxAge) {
        return ResponseCookie.from(SecurityConstants.REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(properties.auth().cookieSecure())
                .sameSite("Strict")
                .path(SecurityConstants.REFRESH_COOKIE_PATH)
                .maxAge(maxAge)
                .build()
                .toString();
    }

    static class CookieClearingInvalidTokenException extends RuntimeException {
        CookieClearingInvalidTokenException(String message) {
            super(message);
        }
    }
}
