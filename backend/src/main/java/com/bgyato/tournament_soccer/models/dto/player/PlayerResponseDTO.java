package com.bgyato.tournament_soccer.models.dto.player;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.bgyato.tournament_soccer.models.entities.PlayerEntity;
import com.bgyato.tournament_soccer.models.enums.PlayerPosition;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlayerResponseDTO {
    private final Long id;
    private final Long teamId;
    private final String firstName;
    private final String lastName;
    /** Only included for the tournament's managers. */
    private final String documentNumber;
    private final Integer shirtNumber;
    private final PlayerPosition position;
    /** Only included for the tournament's managers. */
    private final LocalDate birthDate;
    private final boolean active;

    public static PlayerResponseDTO from(PlayerEntity p, boolean includePrivate) {
        return PlayerResponseDTO.builder()
                .id(p.getId())
                .teamId(p.getTeam().getId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .documentNumber(includePrivate ? p.getDocumentNumber() : null)
                .shirtNumber(p.getShirtNumber())
                .position(p.getPosition())
                .birthDate(includePrivate ? p.getBirthDate() : null)
                .active(p.isActive())
                .build();
    }
}
