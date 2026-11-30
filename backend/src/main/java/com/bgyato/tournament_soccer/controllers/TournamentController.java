package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.tournament.TournamentCreateDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentResponseDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Tournament management for organizers (own tournaments) and the superadmin (all of them). */
@RestController
@RequestMapping("/api/tournaments")
@PreAuthorize("hasAnyRole('SUPERADMIN', 'ORGANIZER')")
@RequiredArgsConstructor
public class TournamentController {

    private final ITournamentService tournamentService;

    @GetMapping
    public ResponseEntity<List<TournamentResponseDTO>> getManagedTournaments(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(tournamentService.getManagedTournaments(AuthenticatedUser.from(jwt)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TournamentResponseDTO> getManagedTournament(@PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(tournamentService.getManagedTournament(id, AuthenticatedUser.from(jwt)));
    }

    @PostMapping
    public ResponseEntity<TournamentResponseDTO> createTournament(@Valid @RequestBody TournamentCreateDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tournamentService.createTournament(dto, AuthenticatedUser.from(jwt)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TournamentResponseDTO> updateTournament(@PathVariable Long id,
            @Valid @RequestBody TournamentUpdateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(tournamentService.updateTournament(id, dto, AuthenticatedUser.from(jwt)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTournament(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        tournamentService.deleteTournament(id, AuthenticatedUser.from(jwt));
        return ResponseEntity.noContent().build();
    }
}
