package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.team.TeamCreateDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamResponseDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.ITeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}/teams")
@PreAuthorize("hasAnyRole('SUPERADMIN', 'ORGANIZER')")
@RequiredArgsConstructor
public class TeamController {

    private final ITeamService teamService;

    @GetMapping
    public ResponseEntity<List<TeamResponseDTO>> getTeams(@PathVariable Long tournamentId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(teamService.getTeams(tournamentId, AuthenticatedUser.from(jwt)));
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TeamResponseDTO> getTeam(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(teamService.getTeam(tournamentId, teamId, AuthenticatedUser.from(jwt)));
    }

    @PostMapping
    public ResponseEntity<TeamResponseDTO> createTeam(@PathVariable Long tournamentId,
            @Valid @RequestBody TeamCreateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(teamService.createTeam(tournamentId, dto, AuthenticatedUser.from(jwt)));
    }

    @PatchMapping("/{teamId}")
    public ResponseEntity<TeamResponseDTO> updateTeam(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @Valid @RequestBody TeamUpdateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(teamService.updateTeam(tournamentId, teamId, dto, AuthenticatedUser.from(jwt)));
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @AuthenticationPrincipal Jwt jwt) {
        teamService.deleteTeam(tournamentId, teamId, AuthenticatedUser.from(jwt));
        return ResponseEntity.noContent().build();
    }
}
