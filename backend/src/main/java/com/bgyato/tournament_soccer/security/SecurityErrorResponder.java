package com.bgyato.tournament_soccer.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Writes 401/403 errors raised by the security filter chain (before reaching a controller)
 * with the same shape as {@code ErrorInfo}.
 */
@Component
public class SecurityErrorResponder implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        write(response, HttpStatus.UNAUTHORIZED, "3001",
                "Debes iniciar sesión o tu sesión expiró.", "AuthenticationException");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        write(response, HttpStatus.FORBIDDEN, "3002",
                "No tienes permisos para realizar esta acción.", "AccessDeniedException");
    }

    private static void write(HttpServletResponse response, HttpStatus status, String code, String description,
            String exception) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        // Fixed, server-controlled values only: no escaping needed.
        response.getWriter().write("{\"code\":\"" + code + "\",\"timestamp\":\"" + LocalDateTime.now()
                + "\",\"description\":\"" + description + "\",\"exception\":\"" + exception + "\"}");
    }
}
