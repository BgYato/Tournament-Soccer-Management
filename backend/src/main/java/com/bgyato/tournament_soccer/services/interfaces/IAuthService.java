package com.bgyato.tournament_soccer.services.interfaces;

import com.bgyato.tournament_soccer.models.dto.auth.AuthResponseDTO;
import com.bgyato.tournament_soccer.models.dto.auth.LoginRequestDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;

public interface IAuthService {

    AuthResponseDTO login(LoginRequestDTO request);

    /** Rotates the refresh token: the given one is revoked and a new pair is issued. */
    AuthResponseDTO refresh(String refreshToken);

    void logout(String refreshToken);

    UserResponseDTO getCurrentUser(Long userId);
}
