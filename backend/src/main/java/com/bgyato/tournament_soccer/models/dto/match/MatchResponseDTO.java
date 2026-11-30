package com.bgyato.tournament_soccer.models.dto.match;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import com.bgyato.tournament_soccer.models.entities.MatchEntity;
import com.bgyato.tournament_soccer.models.enums.MatchStatus;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MatchResponseDTO {
    private final Long id;
    private final Integer round;
    private final TeamRefDTO homeTeam;
    private final TeamRefDTO awayTeam;
    private final LocalDateTime scheduledAt;
    private final String venue;
    private final MatchStatus status;
    private final Integer homeScore;
    private final Integer awayScore;
    /** Only in detail responses. */
    private final List<MatchEventDTO> events;

    public static MatchResponseDTO from(MatchEntity m, List<MatchEventDTO> events) {
        return MatchResponseDTO.builder()
                .id(m.getId())
                .round(m.getRound())
                .homeTeam(TeamRefDTO.from(m.getHomeTeam()))
                .awayTeam(TeamRefDTO.from(m.getAwayTeam()))
                .scheduledAt(m.getScheduledAt())
                .venue(m.getVenue())
                .status(m.getStatus())
                .homeScore(m.getHomeScore())
                .awayScore(m.getAwayScore())
                .events(events)
                .build();
    }
}
