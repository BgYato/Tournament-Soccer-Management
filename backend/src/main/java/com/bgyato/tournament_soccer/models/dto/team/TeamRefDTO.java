package com.bgyato.tournament_soccer.models.dto.team;

import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import lombok.*;

/** Compact team reference used inside matches and tables. */
@Getter
@AllArgsConstructor
public class TeamRefDTO {
    private final Long id;
    private final String name;
    private final String shortName;
    private final String color;

    public static TeamRefDTO from(TeamEntity t) {
        return new TeamRefDTO(t.getId(), t.getName(), t.getShortName(), t.getColor());
    }
}
