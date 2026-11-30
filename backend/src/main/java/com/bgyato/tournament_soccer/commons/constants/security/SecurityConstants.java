package com.bgyato.tournament_soccer.commons.constants.security;

public final class SecurityConstants {

    /** JWT claim that carries the user's role (SUPERADMIN, ORGANIZER). */
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_NAME = "name";
    public static final String ROLE_PREFIX = "ROLE_";

    public static final String REFRESH_COOKIE = "refresh_token";
    public static final String REFRESH_COOKIE_PATH = "/api/auth";

    public static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/public/**",
            "/actuator/health",
            "/error"
    };

    private SecurityConstants() {
    }
}
