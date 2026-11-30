package com.bgyato.tournament_soccer.models.dto.auth;

import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private final String accessToken;
    /** Sent to the browser as an httpOnly cookie, never in the JSON body. */
    @JsonIgnore
    private final String refreshToken;
    private final String tokenType;
    /** Access token lifetime in seconds. */
    private final long expiresIn;
    private final UserResponseDTO user;
}
