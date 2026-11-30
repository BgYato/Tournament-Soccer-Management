package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.player.PlayerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerResponseDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IPlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}/teams/{teamId}/players")
@PreAuthorize("hasAnyRole('SUPERADMIN', 'ORGANIZER')")
@RequiredArgsConstructor
public class PlayerController {

    private final IPlayerService playerService;

    @GetMapping
    public ResponseEntity<List<PlayerResponseDTO>> getPlayers(@PathVariable Long tournamentId,
            @PathVariable Long teamId, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(playerService.getPlayers(tournamentId, teamId, AuthenticatedUser.from(jwt)));
    }

    @PostMapping
    public ResponseEntity<PlayerResponseDTO> createPlayer(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @Valid @RequestBody PlayerCreateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(playerService.createPlayer(tournamentId, teamId, dto, AuthenticatedUser.from(jwt)));
    }

    @PatchMapping("/{playerId}")
    public ResponseEntity<PlayerResponseDTO> updatePlayer(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @PathVariable Long playerId, @Valid @RequestBody PlayerUpdateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                playerService.updatePlayer(tournamentId, teamId, playerId, dto, AuthenticatedUser.from(jwt)));
    }

    @DeleteMapping("/{playerId}")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long tournamentId, @PathVariable Long teamId,
            @PathVariable Long playerId, @AuthenticationPrincipal Jwt jwt) {
        playerService.deletePlayer(tournamentId, teamId, playerId, AuthenticatedUser.from(jwt));
        return ResponseEntity.noContent().build();
    }
}
