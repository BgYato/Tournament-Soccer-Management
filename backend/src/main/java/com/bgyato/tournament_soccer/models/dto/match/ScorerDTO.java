package com.bgyato.tournament_soccer.models.dto.match;

import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class ScorerDTO {
    private final int position;
    private final Long playerId;
    private final String playerName;
    private final TeamRefDTO team;
    private final long goals;
}
