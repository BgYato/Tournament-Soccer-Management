package com.bgyato.tournament_soccer.models.dto.user;

import java.time.Instant;

import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.models.enums.Role;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private final Long id;
    private final String name;
    private final String email;
    private final Role role;
    private final boolean active;
    private final Instant createdAt;

    public static UserResponseDTO from(UserEntity user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
