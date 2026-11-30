package com.bgyato.tournament_soccer.services.impl;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.bgyato.tournament_soccer.commons.constants.security.SecurityConstants;
import com.bgyato.tournament_soccer.config.AppProperties;
import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.services.interfaces.IJwtService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements IJwtService {

    private final JwtEncoder jwtEncoder;
    private final AppProperties properties;

    @Override
    public String generateAccessToken(UserEntity user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.jwt().issuer())
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plus(properties.jwt().accessTtl()))
                .claim(SecurityConstants.CLAIM_EMAIL, user.getEmail())
                .claim(SecurityConstants.CLAIM_NAME, user.getName())
                .claim(SecurityConstants.CLAIM_ROLE, user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public long getAccessTokenTtlSeconds() {
        return properties.jwt().accessTtl().toSeconds();
    }
}
