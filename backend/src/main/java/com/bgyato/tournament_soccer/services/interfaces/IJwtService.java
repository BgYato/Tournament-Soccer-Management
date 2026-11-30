package com.bgyato.tournament_soccer.services.interfaces;

import com.bgyato.tournament_soccer.models.entities.UserEntity;

public interface IJwtService {

    /** Signed, short-lived access token carrying the user id, email, name and role. */
    String generateAccessToken(UserEntity user);

    long getAccessTokenTtlSeconds();
}
