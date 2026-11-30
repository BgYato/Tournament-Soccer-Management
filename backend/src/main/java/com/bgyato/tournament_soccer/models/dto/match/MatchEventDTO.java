package com.bgyato.tournament_soccer.models.dto.match;

import com.bgyato.tournament_soccer.models.entities.MatchEventEntity;
import com.bgyato.tournament_soccer.models.enums.MatchEventType;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class MatchEventDTO {
    private final Long id;
    private final MatchEventType type;
    private final Integer minute;
    private final Long playerId;
    private final String playerName;
    private final Integer shirtNumber;
    /** Team of the player. For an OWN_GOAL the goal counts for the other team. */
    private final Long teamId;

    public static MatchEventDTO from(MatchEventEntity e) {
        return MatchEventDTO.builder()
                .id(e.getId())
                .type(e.getType())
                .minute(e.getMinute())
                .playerId(e.getPlayer().getId())
                .playerName(e.getPlayer().getFirstName() + " " + e.getPlayer().getLastName())
                .shirtNumber(e.getPlayer().getShirtNumber())
                .teamId(e.getTeam().getId())
                .build();
    }
}
