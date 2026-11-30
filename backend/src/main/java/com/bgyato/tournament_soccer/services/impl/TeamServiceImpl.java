package com.bgyato.tournament_soccer.services.impl;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.exceptions.commons.EntityAlreadyExistsException;
import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidRequestException;
import com.bgyato.tournament_soccer.models.dto.player.PlayerResponseDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamCreateDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamResponseDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamUpdateDTO;
import com.bgyato.tournament_soccer.models.entities.PlayerEntity;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import com.bgyato.tournament_soccer.repositories.IMatchRepository;
import com.bgyato.tournament_soccer.repositories.IPlayerRepository;
import com.bgyato.tournament_soccer.repositories.ITeamRepository;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.ITeamService;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements ITeamService {

    /** Teams can only be added or removed before the tournament starts. */
    private static final Set<TournamentStatus> ROSTER_OPEN =
            EnumSet.of(TournamentStatus.DRAFT, TournamentStatus.REGISTRATION);

    private final ITeamRepository teamRepository;
    private final IPlayerRepository playerRepository;
    private final IMatchRepository matchRepository;
    private final ITournamentService tournamentService;

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponseDTO> getTeams(Long tournamentId, AuthenticatedUser user) {
        TournamentEntity tournament = tournamentService.findManageableTournament(tournamentId, user);
        return listTeams(tournament.getId(), true);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getTeam(Long tournamentId, Long teamId, AuthenticatedUser user) {
        tournamentService.findManageableTournament(tournamentId, user);
        TeamEntity team = findTeam(tournamentId, teamId);
        List<PlayerEntity> players = playerRepository.findAllByTeamIdOrderByShirtNumberAsc(teamId);
        long active = players.stream().filter(PlayerEntity::isActive).count();
        return TeamResponseDTO.from(team, active, true,
                players.stream().map(p -> PlayerResponseDTO.from(p, true)).toList());
    }

    @Override
    @Transactional
    public TeamResponseDTO createTeam(Long tournamentId, TeamCreateDTO dto, AuthenticatedUser user) {
        TournamentEntity tournament = tournamentService.findManageableTournament(tournamentId, user);
        if (!ROSTER_OPEN.contains(tournament.getStatus())) {
            throw new InvalidRequestException("Solo se pueden inscribir equipos antes de que inicie el torneo.");
        }
        String name = dto.getName().trim();
        if (teamRepository.existsByTournamentIdAndNameIgnoreCase(tournamentId, name)) {
            throw new EntityAlreadyExistsException("Ya existe un equipo con ese nombre en el torneo.");
        }
        TeamEntity team = teamRepository.save(TeamEntity.builder()
                .tournament(tournament)
                .name(name)
                .shortName(dto.getShortName() != null ? dto.getShortName().toUpperCase(Locale.ROOT) : deriveShortName(name))
                .color(blankToNull(dto.getColor()))
                .delegateName(blankToNull(dto.getDelegateName()))
                .delegatePhone(blankToNull(dto.getDelegatePhone()))
                .build());
        return TeamResponseDTO.from(team, 0, true);
    }

    @Override
    @Transactional
    public TeamResponseDTO updateTeam(Long tournamentId, Long teamId, TeamUpdateDTO dto, AuthenticatedUser user) {
        tournamentService.findManageableTournament(tournamentId, user);
        TeamEntity team = findTeam(tournamentId, teamId);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            String name = dto.getName().trim();
            if (teamRepository.existsByTournamentIdAndNameIgnoreCaseAndIdNot(tournamentId, name, teamId)) {
                throw new EntityAlreadyExistsException("Ya existe un equipo con ese nombre en el torneo.");
            }
            team.setName(name);
        }
        if (dto.getShortName() != null) {
            team.setShortName(dto.getShortName().toUpperCase(Locale.ROOT));
        }
        if (dto.getColor() != null) {
            team.setColor(blankToNull(dto.getColor()));
        }
        if (dto.getDelegateName() != null) {
            team.setDelegateName(blankToNull(dto.getDelegateName()));
        }
        if (dto.getDelegatePhone() != null) {
            team.setDelegatePhone(blankToNull(dto.getDelegatePhone()));
        }
        return TeamResponseDTO.from(team, countActive(teamId), true);
    }

    @Override
    @Transactional
    public void deleteTeam(Long tournamentId, Long teamId, AuthenticatedUser user) {
        TournamentEntity tournament = tournamentService.findManageableTournament(tournamentId, user);
        if (!ROSTER_OPEN.contains(tournament.getStatus())) {
            throw new InvalidRequestException("No se pueden retirar equipos de un torneo que ya inició.");
        }
        if (matchRepository.existsByTeamId(teamId)) {
            throw new InvalidRequestException("El equipo ya está en el fixture. Elimina el fixture antes de retirarlo.");
        }
        teamRepository.delete(findTeam(tournamentId, teamId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponseDTO> getPublicTeams(String tournamentSlug) {
        TournamentEntity tournament = tournamentService.findPublicTournament(tournamentSlug);
        return listTeams(tournament.getId(), false);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getPublicTeam(String tournamentSlug, Long teamId) {
        TournamentEntity tournament = tournamentService.findPublicTournament(tournamentSlug);
        TeamEntity team = findTeam(tournament.getId(), teamId);
        List<PlayerResponseDTO> players = playerRepository.findAllByTeamIdAndActiveTrueOrderByShirtNumberAsc(teamId)
                .stream().map(p -> PlayerResponseDTO.from(p, false)).toList();
        return TeamResponseDTO.from(team, players.size(), false, players);
    }

    private List<TeamResponseDTO> listTeams(Long tournamentId, boolean includePrivate) {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : teamRepository.countActivePlayersByTeam(tournamentId)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return teamRepository.findAllByTournamentIdOrderByNameAsc(tournamentId).stream()
                .map(t -> TeamResponseDTO.from(t, counts.getOrDefault(t.getId(), 0L), includePrivate))
                .toList();
    }

    private long countActive(Long teamId) {
        return playerRepository.findAllByTeamIdAndActiveTrueOrderByShirtNumberAsc(teamId).size();
    }

    private TeamEntity findTeam(Long tournamentId, Long teamId) {
        return teamRepository.findByIdAndTournamentId(teamId, tournamentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipo no encontrado."));
    }

    /** "Rayo Vallecano del Sur" -> "RVS"; "Rayo" -> "RAY". */
    static String deriveShortName(String name) {
        String clean = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9 ]", " ")
                .trim();
        String[] words = clean.split("\\s+");
        StringBuilder sb = new StringBuilder();
        if (words.length >= 2) {
            for (String w : words) {
                if (!w.isEmpty() && sb.length() < 3) {
                    sb.append(w.charAt(0));
                }
            }
        } else {
            sb.append(clean.replace(" ", ""), 0, Math.min(3, clean.replace(" ", "").length()));
        }
        while (sb.length() < 2) {
            sb.append('X');
        }
        return sb.toString();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
