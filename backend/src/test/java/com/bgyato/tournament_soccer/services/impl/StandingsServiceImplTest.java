package com.bgyato.tournament_soccer.services.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bgyato.tournament_soccer.models.dto.match.StandingRowDTO;
import com.bgyato.tournament_soccer.models.entities.MatchEntity;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import com.bgyato.tournament_soccer.models.enums.MatchStatus;

class StandingsServiceImplTest {

    private static TeamEntity team(long id, String name) {
        return TeamEntity.builder().id(id).name(name).shortName(name.substring(0, 3).toUpperCase()).build();
    }

    private static MatchEntity played(TeamEntity home, TeamEntity away, int hs, int as) {
        return MatchEntity.builder().homeTeam(home).awayTeam(away).homeScore(hs).awayScore(as)
                .status(MatchStatus.PLAYED).build();
    }

    @Test
    void pointsGoalsAndTieBreakers() {
        TeamEntity a = team(1, "Atlético");
        TeamEntity b = team(2, "Boca Chica");
        TeamEntity c = team(3, "Cóndores");
        TeamEntity d = team(4, "Deportivo");

        List<StandingRowDTO> rows = StandingsServiceImpl.compute(List.of(a, b, c, d), List.of(
                played(a, b, 2, 0),   // A win
                played(c, d, 1, 1),   // draw
                played(b, c, 3, 1),   // B win
                played(d, a, 0, 0))); // draw

        // A: 4 pts (+2). B: 3 pts (0). C: 1 pt (-2, GF 2). D: 2 pts (0, GF 1).
        assertThat(rows).extracting(r -> r.getTeam().getName())
                .containsExactly("Atlético", "Boca Chica", "Deportivo", "Cóndores");
        StandingRowDTO first = rows.get(0);
        assertThat(first.getPoints()).isEqualTo(4);
        assertThat(first.getPlayed()).isEqualTo(2);
        assertThat(first.getGoalDifference()).isEqualTo(2);
        assertThat(first.getForm()).containsExactly("W", "D");
        assertThat(rows).extracting(StandingRowDTO::getPosition).containsExactly(1, 2, 3, 4);
    }

    @Test
    void teamsWithoutMatchesAppearWithZeros() {
        List<StandingRowDTO> rows = StandingsServiceImpl.compute(List.of(team(1, "Zeta"), team(2, "Alfa")), List.of());
        assertThat(rows).extracting(r -> r.getTeam().getName()).containsExactly("Alfa", "Zeta");
        assertThat(rows.get(0).getPoints()).isZero();
        assertThat(rows.get(0).getForm()).isEmpty();
    }

    @Test
    void formKeepsOnlyTheLastFive() {
        TeamEntity a = team(1, "Atlético");
        TeamEntity b = team(2, "Boca Chica");
        List<MatchEntity> matches = List.of(
                played(a, b, 1, 0), played(a, b, 1, 0), played(a, b, 0, 0),
                played(a, b, 0, 1), played(a, b, 2, 0), played(a, b, 3, 3));
        StandingRowDTO first = StandingsServiceImpl.compute(List.of(a, b), matches).get(0);
        assertThat(first.getForm()).containsExactly("W", "D", "L", "W", "D");
    }
}
