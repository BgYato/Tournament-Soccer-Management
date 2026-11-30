package com.bgyato.tournament_soccer.models.dto.auth;

import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;
    /** Access token lifetime in seconds. */
    private final long expiresIn;
    private final UserResponseDTO user;
}
