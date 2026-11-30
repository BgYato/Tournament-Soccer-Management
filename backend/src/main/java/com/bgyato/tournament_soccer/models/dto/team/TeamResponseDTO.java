package com.bgyato.tournament_soccer.models.dto.team;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.bgyato.tournament_soccer.models.dto.player.PlayerResponseDTO;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeamResponseDTO {
    private final Long id;
    private final Long tournamentId;
    private final String name;
    private final String shortName;
    private final String color;
    private final String delegateName;
    /** Only included for the tournament's managers. */
    private final String delegatePhone;
    private final long playerCount;
    /** Only included in detail responses. */
    private final List<PlayerResponseDTO> players;

    public static TeamResponseDTO from(TeamEntity team, long playerCount, boolean includePrivate) {
        return from(team, playerCount, includePrivate, null);
    }

    public static TeamResponseDTO from(TeamEntity team, long playerCount, boolean includePrivate,
            List<PlayerResponseDTO> players) {
        return TeamResponseDTO.builder()
                .id(team.getId())
                .tournamentId(team.getTournament().getId())
                .name(team.getName())
                .shortName(team.getShortName())
                .color(team.getColor())
                .delegateName(team.getDelegateName())
                .delegatePhone(includePrivate ? team.getDelegatePhone() : null)
                .playerCount(playerCount)
                .players(players)
                .build();
    }
}
