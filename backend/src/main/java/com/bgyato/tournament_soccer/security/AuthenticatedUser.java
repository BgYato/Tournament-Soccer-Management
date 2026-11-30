package com.bgyato.tournament_soccer.security;

import org.springframework.security.oauth2.jwt.Jwt;

import com.bgyato.tournament_soccer.commons.constants.security.SecurityConstants;
import com.bgyato.tournament_soccer.models.enums.Role;

/** Identity of the caller, taken from the validated access token. */
public record AuthenticatedUser(Long id, String email, Role role) {

    public static AuthenticatedUser from(Jwt jwt) {
        return new AuthenticatedUser(
                Long.valueOf(jwt.getSubject()),
                jwt.getClaimAsString(SecurityConstants.CLAIM_EMAIL),
                Role.valueOf(jwt.getClaimAsString(SecurityConstants.CLAIM_ROLE)));
    }

    public boolean isSuperAdmin() {
        return role == Role.SUPERADMIN;
    }
}
