package com.bgyato.tournament_soccer.models.dto.match;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import lombok.*;

@Getter
@AllArgsConstructor
public class FixtureRoundDTO {
    private final Integer round;
    private final List<MatchResponseDTO> matches;
    /** Teams with no match in this round (odd number of teams). */
    private final List<TeamRefDTO> restingTeams;
}
