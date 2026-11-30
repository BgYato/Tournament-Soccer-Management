package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.match.FixtureGenerateDTO;
import com.bgyato.tournament_soccer.models.dto.match.FixtureRoundDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchResponseDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchResultDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IMatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}")
@PreAuthorize("hasAnyRole('SUPERADMIN', 'ORGANIZER')")
@RequiredArgsConstructor
public class MatchController {

    private final IMatchService matchService;

    @GetMapping("/matches")
    public ResponseEntity<List<FixtureRoundDTO>> getFixture(@PathVariable Long tournamentId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matchService.getFixture(tournamentId, AuthenticatedUser.from(jwt)));
    }

    @GetMapping("/matches/{matchId}")
    public ResponseEntity<MatchResponseDTO> getMatch(@PathVariable Long tournamentId, @PathVariable Long matchId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matchService.getMatch(tournamentId, matchId, AuthenticatedUser.from(jwt)));
    }

    @PostMapping("/fixture")
    public ResponseEntity<List<FixtureRoundDTO>> generateFixture(@PathVariable Long tournamentId,
            @Valid @RequestBody FixtureGenerateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matchService.generateFixture(tournamentId, dto, AuthenticatedUser.from(jwt)));
    }

    @DeleteMapping("/fixture")
    public ResponseEntity<Void> deleteFixture(@PathVariable Long tournamentId, @AuthenticationPrincipal Jwt jwt) {
        matchService.deleteFixture(tournamentId, AuthenticatedUser.from(jwt));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/matches/{matchId}")
    public ResponseEntity<MatchResponseDTO> updateMatch(@PathVariable Long tournamentId, @PathVariable Long matchId,
            @Valid @RequestBody MatchUpdateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matchService.updateMatch(tournamentId, matchId, dto, AuthenticatedUser.from(jwt)));
    }

    @PutMapping("/matches/{matchId}/result")
    public ResponseEntity<MatchResponseDTO> saveResult(@PathVariable Long tournamentId, @PathVariable Long matchId,
            @Valid @RequestBody MatchResultDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matchService.saveResult(tournamentId, matchId, dto, AuthenticatedUser.from(jwt)));
    }

    @DeleteMapping("/matches/{matchId}/result")
    public ResponseEntity<MatchResponseDTO> clearResult(@PathVariable Long tournamentId, @PathVariable Long matchId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(matchService.clearResult(tournamentId, matchId, AuthenticatedUser.from(jwt)));
    }
}
