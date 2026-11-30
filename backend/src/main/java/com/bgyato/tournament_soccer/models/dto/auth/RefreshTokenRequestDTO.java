package com.bgyato.tournament_soccer.models.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequestDTO {
    @NotBlank(message = "El refresh token es obligatorio.")
    private String refreshToken;
}
