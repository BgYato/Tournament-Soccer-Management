package com.bgyato.tournament_soccer.models.dto.match;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class StandingRowDTO {
    private final int position;
    private final TeamRefDTO team;
    private final int played;
    private final int won;
    private final int drawn;
    private final int lost;
    private final int goalsFor;
    private final int goalsAgainst;
    private final int goalDifference;
    private final int points;
    /** Last results, oldest first: W (win), D (draw), L (loss). At most 5. */
    private final List<String> form;
}
