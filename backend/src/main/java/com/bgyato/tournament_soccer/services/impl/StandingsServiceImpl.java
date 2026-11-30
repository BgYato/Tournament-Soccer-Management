package com.bgyato.tournament_soccer.services.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.models.dto.match.ScorerDTO;
import com.bgyato.tournament_soccer.models.dto.match.StandingRowDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import com.bgyato.tournament_soccer.models.entities.MatchEntity;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.MatchEventType;
import com.bgyato.tournament_soccer.models.enums.MatchStatus;
import com.bgyato.tournament_soccer.repositories.IMatchEventRepository;
import com.bgyato.tournament_soccer.repositories.IMatchRepository;
import com.bgyato.tournament_soccer.repositories.ITeamRepository;
import com.bgyato.tournament_soccer.services.interfaces.IStandingsService;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StandingsServiceImpl implements IStandingsService {

    static final int WIN_POINTS = 3;
    static final int DRAW_POINTS = 1;
    static final int FORM_LENGTH = 5;

    private final ITournamentService tournamentService;
    private final ITeamRepository teamRepository;
    private final IMatchRepository matchRepository;
    private final IMatchEventRepository eventRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StandingRowDTO> getPublicStandings(String slug) {
        TournamentEntity t = tournamentService.findPublicTournament(slug);
        return compute(teamRepository.findAllByTournamentIdOrderByNameAsc(t.getId()),
                matchRepository.findAllByTournamentIdAndStatusOrderByRoundAscIdAsc(t.getId(), MatchStatus.PLAYED));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScorerDTO> getPublicScorers(String slug) {
        TournamentEntity t = tournamentService.findPublicTournament(slug);
        Map<Long, TeamRefDTO> teams = new HashMap<>();
        teamRepository.findAllByTournamentIdOrderByNameAsc(t.getId()).forEach(team -> teams.put(team.getId(), TeamRefDTO.from(team)));
        List<ScorerDTO> scorers = new ArrayList<>();
        int position = 0;
        long previousGoals = -1;
        List<Object[]> rows = eventRepository.countByPlayer(t.getId(), MatchEventType.GOAL);
        for (int i = 0; i < rows.size(); i++) {
            Object[] r = rows.get(i);
            long goals = (Long) r[4];
            if (goals != previousGoals) {
                position = i + 1; // ties share the position
                previousGoals = goals;
            }
            scorers.add(ScorerDTO.builder()
                    .position(position)
                    .playerId((Long) r[0])
                    .playerName(r[1] + " " + r[2])
                    .team(teams.get((Long) r[3]))
                    .goals(goals)
                    .build());
        }
        return scorers;
    }

    /**
     * Standings from played matches: 3 points per win, 1 per draw.
     * Ties are broken by goal difference, then goals scored, then name.
     */
    static List<StandingRowDTO> compute(List<TeamEntity> teams, List<MatchEntity> playedMatches) {
        Map<Long, Acc> table = new LinkedHashMap<>();
        teams.forEach(t -> table.put(t.getId(), new Acc(t)));
        for (MatchEntity m : playedMatches) {
            Acc home = table.get(m.getHomeTeam().getId());
            Acc away = table.get(m.getAwayTeam().getId());
            if (home == null || away == null || m.getHomeScore() == null || m.getAwayScore() == null) {
                continue;
            }
            home.add(m.getHomeScore(), m.getAwayScore());
            away.add(m.getAwayScore(), m.getHomeScore());
        }
        List<Acc> sorted = new ArrayList<>(table.values());
        sorted.sort(Comparator.comparingInt(Acc::points).reversed()
                .thenComparing(Comparator.comparingInt(Acc::goalDifference).reversed())
                .thenComparing(Comparator.comparingInt((Acc a) -> a.goalsFor).reversed())
                .thenComparing(a -> a.team.getName(), String.CASE_INSENSITIVE_ORDER));

        List<StandingRowDTO> rows = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Acc a = sorted.get(i);
            rows.add(StandingRowDTO.builder()
                    .position(i + 1)
                    .team(TeamRefDTO.from(a.team))
                    .played(a.won + a.drawn + a.lost)
                    .won(a.won)
                    .drawn(a.drawn)
                    .lost(a.lost)
                    .goalsFor(a.goalsFor)
                    .goalsAgainst(a.goalsAgainst)
                    .goalDifference(a.goalDifference())
                    .points(a.points())
                    .form(a.form.subList(Math.max(0, a.form.size() - FORM_LENGTH), a.form.size()))
                    .build());
        }
        return rows;
    }

    private static final class Acc {
        private final TeamEntity team;
        private int won;
        private int drawn;
        private int lost;
        private int goalsFor;
        private int goalsAgainst;
        private final List<String> form = new ArrayList<>();

        Acc(TeamEntity team) {
            this.team = team;
        }

        void add(int scored, int conceded) {
            goalsFor += scored;
            goalsAgainst += conceded;
            if (scored > conceded) {
                won++;
                form.add("W");
            } else if (scored == conceded) {
                drawn++;
                form.add("D");
            } else {
                lost++;
                form.add("L");
            }
        }

        int points() {
            return won * WIN_POINTS + drawn * DRAW_POINTS;
        }

        int goalDifference() {
            return goalsFor - goalsAgainst;
        }
    }
}
