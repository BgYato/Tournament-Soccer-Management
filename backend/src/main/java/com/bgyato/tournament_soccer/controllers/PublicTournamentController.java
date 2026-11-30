package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.match.FixtureRoundDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchResponseDTO;
import com.bgyato.tournament_soccer.models.dto.match.ScorerDTO;
import com.bgyato.tournament_soccer.models.dto.match.StandingRowDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamResponseDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentResponseDTO;
import com.bgyato.tournament_soccer.services.interfaces.IMatchService;
import com.bgyato.tournament_soccer.services.interfaces.IStandingsService;
import com.bgyato.tournament_soccer.services.interfaces.ITeamService;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import lombok.RequiredArgsConstructor;

/** Read-only endpoints for the public (no login). Drafts are never exposed here. */
@RestController
@RequestMapping("/api/public/tournaments")
@RequiredArgsConstructor
public class PublicTournamentController {

    private final ITournamentService tournamentService;
    private final ITeamService teamService;
    private final IMatchService matchService;
    private final IStandingsService standingsService;

    @GetMapping
    public ResponseEntity<List<TournamentResponseDTO>> getPublicTournaments() {
        return ResponseEntity.ok(tournamentService.getPublicTournaments());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<TournamentResponseDTO> getPublicTournament(@PathVariable String slug) {
        return ResponseEntity.ok(tournamentService.getPublicTournamentBySlug(slug));
    }

    @GetMapping("/{slug}/teams")
    public ResponseEntity<List<TeamResponseDTO>> getPublicTeams(@PathVariable String slug) {
        return ResponseEntity.ok(teamService.getPublicTeams(slug));
    }

    @GetMapping("/{slug}/teams/{teamId}")
    public ResponseEntity<TeamResponseDTO> getPublicTeam(@PathVariable String slug, @PathVariable Long teamId) {
        return ResponseEntity.ok(teamService.getPublicTeam(slug, teamId));
    }

    @GetMapping("/{slug}/matches")
    public ResponseEntity<List<FixtureRoundDTO>> getPublicFixture(@PathVariable String slug) {
        return ResponseEntity.ok(matchService.getPublicFixture(slug));
    }

    @GetMapping("/{slug}/matches/{matchId}")
    public ResponseEntity<MatchResponseDTO> getPublicMatch(@PathVariable String slug, @PathVariable Long matchId) {
        return ResponseEntity.ok(matchService.getPublicMatch(slug, matchId));
    }

    @GetMapping("/{slug}/standings")
    public ResponseEntity<List<StandingRowDTO>> getPublicStandings(@PathVariable String slug) {
        return ResponseEntity.ok(standingsService.getPublicStandings(slug));
    }

    @GetMapping("/{slug}/scorers")
    public ResponseEntity<List<ScorerDTO>> getPublicScorers(@PathVariable String slug) {
        return ResponseEntity.ok(standingsService.getPublicScorers(slug));
    }
}
