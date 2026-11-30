package com.bgyato.tournament_soccer.services.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.exceptions.commons.EntityAlreadyExistsException;
import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidRequestException;
import com.bgyato.tournament_soccer.models.dto.player.PlayerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerResponseDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerUpdateDTO;
import com.bgyato.tournament_soccer.models.entities.PlayerEntity;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import com.bgyato.tournament_soccer.repositories.IMatchEventRepository;
import com.bgyato.tournament_soccer.repositories.IPlayerRepository;
import com.bgyato.tournament_soccer.repositories.ITeamRepository;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IPlayerService;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlayerServiceImpl implements IPlayerService {

    private final IPlayerRepository playerRepository;
    private final IMatchEventRepository eventRepository;
    private final ITeamRepository teamRepository;
    private final ITournamentService tournamentService;

    @Override
    @Transactional(readOnly = true)
    public List<PlayerResponseDTO> getPlayers(Long tournamentId, Long teamId, AuthenticatedUser user) {
        tournamentService.findManageableTournament(tournamentId, user);
        findTeam(tournamentId, teamId);
        return playerRepository.findAllByTeamIdOrderByShirtNumberAsc(teamId).stream()
                .map(p -> PlayerResponseDTO.from(p, true)).toList();
    }

    @Override
    @Transactional
    public PlayerResponseDTO createPlayer(Long tournamentId, Long teamId, PlayerCreateDTO dto, AuthenticatedUser user) {
        TournamentEntity tournament = editableTournament(tournamentId, user);
        TeamEntity team = findTeam(tournamentId, teamId);
        String document = normalizeDocument(dto.getDocumentNumber());
        assertDocumentFree(tournament.getId(), document, null);
        if (playerRepository.existsByTeamIdAndShirtNumber(teamId, dto.getShirtNumber())) {
            throw new EntityAlreadyExistsException("Ya hay un jugador con la camiseta " + dto.getShirtNumber() + " en este equipo.");
        }
        PlayerEntity player = playerRepository.save(PlayerEntity.builder()
                .team(team)
                .firstName(dto.getFirstName().trim())
                .lastName(dto.getLastName().trim())
                .documentNumber(document)
                .shirtNumber(dto.getShirtNumber())
                .position(dto.getPosition())
                .birthDate(dto.getBirthDate())
                .build());
        return PlayerResponseDTO.from(player, true);
    }

    @Override
    @Transactional
    public PlayerResponseDTO updatePlayer(Long tournamentId, Long teamId, Long playerId, PlayerUpdateDTO dto,
            AuthenticatedUser user) {
        TournamentEntity tournament = editableTournament(tournamentId, user);
        findTeam(tournamentId, teamId);
        PlayerEntity player = playerRepository.findByIdAndTeamId(playerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException("Jugador no encontrado."));
        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            player.setFirstName(dto.getFirstName().trim());
        }
        if (dto.getLastName() != null && !dto.getLastName().isBlank()) {
            player.setLastName(dto.getLastName().trim());
        }
        if (dto.getDocumentNumber() != null) {
            String document = normalizeDocument(dto.getDocumentNumber());
            assertDocumentFree(tournament.getId(), document, playerId);
            player.setDocumentNumber(document);
        }
        if (dto.getShirtNumber() != null) {
            if (playerRepository.existsByTeamIdAndShirtNumberAndIdNot(teamId, dto.getShirtNumber(), playerId)) {
                throw new EntityAlreadyExistsException("Ya hay un jugador con la camiseta " + dto.getShirtNumber() + " en este equipo.");
            }
            player.setShirtNumber(dto.getShirtNumber());
        }
        if (dto.getPosition() != null) {
            player.setPosition(dto.getPosition());
        }
        if (dto.getBirthDate() != null) {
            player.setBirthDate(dto.getBirthDate());
        }
        if (dto.getActive() != null) {
            player.setActive(dto.getActive());
        }
        return PlayerResponseDTO.from(player, true);
    }

    @Override
    @Transactional
    public void deletePlayer(Long tournamentId, Long teamId, Long playerId, AuthenticatedUser user) {
        editableTournament(tournamentId, user);
        findTeam(tournamentId, teamId);
        PlayerEntity player = playerRepository.findByIdAndTeamId(playerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException("Jugador no encontrado."));
        if (eventRepository.existsByPlayerId(playerId)) {
            throw new InvalidRequestException("El jugador tiene goles o tarjetas registrados. Dalo de baja en lugar de borrarlo.");
        }
        playerRepository.delete(player);
    }

    private TournamentEntity editableTournament(Long tournamentId, AuthenticatedUser user) {
        TournamentEntity tournament = tournamentService.findManageableTournament(tournamentId, user);
        if (tournament.getStatus() == TournamentStatus.FINISHED) {
            throw new InvalidRequestException("El torneo ya terminó: las nóminas no se pueden modificar.");
        }
        return tournament;
    }

    private TeamEntity findTeam(Long tournamentId, Long teamId) {
        return teamRepository.findByIdAndTournamentId(teamId, tournamentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipo no encontrado."));
    }

    /** A person can only play for one team per tournament. */
    private void assertDocumentFree(Long tournamentId, String document, Long currentPlayerId) {
        playerRepository.findInTournamentByDocument(tournamentId, document)
                .filter(existing -> !existing.getId().equals(currentPlayerId))
                .ifPresent(existing -> {
                    throw new EntityAlreadyExistsException(
                            "Ese documento ya está inscrito en el equipo " + existing.getTeam().getName() + ".");
                });
    }

    private static String normalizeDocument(String document) {
        return document.trim().toUpperCase(Locale.ROOT);
    }
}
