package com.bgyato.tournament_soccer.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Auth auth, Cors cors, SuperAdmin superAdmin) {

    public record Jwt(String secret, String issuer, Duration accessTtl, Duration refreshTtl) {
    }

    /** cookieSecure must be true in production (HTTPS). */
    public record Auth(boolean cookieSecure) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record SuperAdmin(String name, String email, String password) {
    }
}
