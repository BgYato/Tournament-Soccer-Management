package com.bgyato.tournament_soccer.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidRequestException;
import com.bgyato.tournament_soccer.models.dto.match.*;
import com.bgyato.tournament_soccer.models.dto.team.TeamRefDTO;
import com.bgyato.tournament_soccer.models.entities.MatchEntity;
import com.bgyato.tournament_soccer.models.entities.MatchEventEntity;
import com.bgyato.tournament_soccer.models.entities.PlayerEntity;
import com.bgyato.tournament_soccer.models.entities.TeamEntity;
import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.MatchEventType;
import com.bgyato.tournament_soccer.models.enums.MatchStatus;
import com.bgyato.tournament_soccer.models.enums.TournamentFormat;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import com.bgyato.tournament_soccer.repositories.IMatchEventRepository;
import com.bgyato.tournament_soccer.repositories.IMatchRepository;
import com.bgyato.tournament_soccer.repositories.IPlayerRepository;
import com.bgyato.tournament_soccer.repositories.ITeamRepository;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IMatchService;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import com.bgyato.tournament_soccer.services.scheduling.RoundRobinScheduler;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements IMatchService {

    private static final int DEFAULT_DAYS_BETWEEN_ROUNDS = 7;

    private final IMatchRepository matchRepository;
    private final IMatchEventRepository eventRepository;
    private final ITeamRepository teamRepository;
    private final IPlayerRepository playerRepository;
    private final ITournamentService tournamentService;
    private final Random random = new Random();

    @Override
    @Transactional(readOnly = true)
    public List<FixtureRoundDTO> getFixture(Long tournamentId, AuthenticatedUser user) {
        return buildFixture(tournamentService.findManageableTournament(tournamentId, user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FixtureRoundDTO> getPublicFixture(String slug) {
        return buildFixture(tournamentService.findPublicTournament(slug));
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponseDTO getMatch(Long tournamentId, Long matchId, AuthenticatedUser user) {
        tournamentService.findManageableTournament(tournamentId, user);
        return withEvents(findMatch(tournamentId, matchId));
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponseDTO getPublicMatch(String slug, Long matchId) {
        TournamentEntity t = tournamentService.findPublicTournament(slug);
        return withEvents(findMatch(t.getId(), matchId));
    }

    @Override
    @Transactional
    public List<FixtureRoundDTO> generateFixture(Long tournamentId, FixtureGenerateDTO dto, AuthenticatedUser user) {
        TournamentEntity t = tournamentService.findManageableTournament(tournamentId, user);
        if (t.getFormat() != TournamentFormat.LEAGUE) {
            throw new InvalidRequestException("Por ahora el fixture automático solo está disponible para torneos de liga.");
        }
        if (t.getStatus() == TournamentStatus.FINISHED) {
            throw new InvalidRequestException("El torneo ya terminó.");
        }
        if (matchRepository.existsByTournamentId(tournamentId)) {
            throw new InvalidRequestException("El torneo ya tiene fixture. Elimínalo primero si quieres generarlo de nuevo.");
        }
        List<TeamEntity> teams = teamRepository.findAllByTournamentIdOrderByNameAsc(tournamentId);
        if (teams.size() < 2) {
            throw new InvalidRequestException("Se necesitan al menos 2 equipos para generar el fixture.");
        }

        int gap = dto.getDaysBetweenRounds() != null ? dto.getDaysBetweenRounds() : DEFAULT_DAYS_BETWEEN_ROUNDS;
        String venue = dto.getVenue() != null && !dto.getVenue().isBlank() ? dto.getVenue().trim() : t.getVenue();
        List<MatchEntity> matches = new ArrayList<>();
        for (var p : RoundRobinScheduler.schedule(teams, Boolean.TRUE.equals(dto.getDoubleRound()), random)) {
            matches.add(MatchEntity.builder()
                    .tournament(t)
                    .round(p.round())
                    .homeTeam(p.home())
                    .awayTeam(p.away())
                    .scheduledAt(scheduleFor(dto.getFirstRoundDate(), dto, gap, p.round()))
                    .venue(venue)
                    .status(MatchStatus.SCHEDULED)
                    .build());
        }
        matchRepository.saveAll(matches);
        t.setStatus(TournamentStatus.IN_PROGRESS);
        return buildFixture(t);
    }

    private static LocalDateTime scheduleFor(LocalDate first, FixtureGenerateDTO dto, int gap, int round) {
        if (first == null) {
            return null;
        }
        LocalDate day = first.plusDays((long) gap * (round - 1));
        return dto.getDefaultTime() != null ? day.atTime(dto.getDefaultTime()) : day.atStartOfDay();
    }

    @Override
    @Transactional
    public void deleteFixture(Long tournamentId, AuthenticatedUser user) {
        TournamentEntity t = tournamentService.findManageableTournament(tournamentId, user);
        if (matchRepository.existsByTournamentIdAndStatus(tournamentId, MatchStatus.PLAYED)) {
            throw new InvalidRequestException("Ya hay partidos jugados: el fixture no se puede eliminar.");
        }
        matchRepository.deleteAllByTournamentId(tournamentId);
        if (t.getStatus() == TournamentStatus.IN_PROGRESS) {
            t.setStatus(TournamentStatus.REGISTRATION);
        }
    }

    @Override
    @Transactional
    public MatchResponseDTO updateMatch(Long tournamentId, Long matchId, MatchUpdateDTO dto, AuthenticatedUser user) {
        editableTournament(tournamentId, user);
        MatchEntity m = findMatch(tournamentId, matchId);
        if (Boolean.TRUE.equals(dto.getClearSchedule())) {
            m.setScheduledAt(null);
        } else if (dto.getScheduledAt() != null) {
            m.setScheduledAt(dto.getScheduledAt());
        }
        if (dto.getVenue() != null) {
            m.setVenue(dto.getVenue().isBlank() ? null : dto.getVenue().trim());
        }
        return withEvents(m);
    }

    @Override
    @Transactional
    public MatchResponseDTO saveResult(Long tournamentId, Long matchId, MatchResultDTO dto, AuthenticatedUser user) {
        editableTournament(tournamentId, user);
        MatchEntity m = findMatch(tournamentId, matchId);
        Long homeId = m.getHomeTeam().getId();
        Long awayId = m.getAwayTeam().getId();

        Set<Long> playerIds = dto.getEvents().stream().map(MatchEventInputDTO::getPlayerId).collect(Collectors.toSet());
        Map<Long, PlayerEntity> players = new HashMap<>();
        playerRepository.findAllById(playerIds).forEach(p -> players.put(p.getId(), p));

        int homeGoals = 0;
        int awayGoals = 0;
        List<MatchEventEntity> events = new ArrayList<>();
        for (MatchEventInputDTO input : dto.getEvents()) {
            PlayerEntity player = players.get(input.getPlayerId());
            Long teamId = player == null ? null : player.getTeam().getId();
            if (teamId == null || (!teamId.equals(homeId) && !teamId.equals(awayId))) {
                throw new InvalidRequestException("Hay un evento con un jugador que no pertenece a ninguno de los dos equipos.");
            }
            boolean home = teamId.equals(homeId);
            if (input.getType() == MatchEventType.GOAL) {
                if (home) homeGoals++; else awayGoals++;
            } else if (input.getType() == MatchEventType.OWN_GOAL) {
                if (home) awayGoals++; else homeGoals++;
            }
            events.add(MatchEventEntity.builder()
                    .match(m)
                    .player(player)
                    .team(player.getTeam())
                    .type(input.getType())
                    .minute(input.getMinute())
                    .build());
        }
        if (homeGoals > dto.getHomeScore() || awayGoals > dto.getAwayScore()) {
            throw new InvalidRequestException("Hay más goles registrados con jugador que goles en el marcador.");
        }

        eventRepository.deleteAllByMatchId(matchId);
        eventRepository.saveAll(events);
        m.setHomeScore(dto.getHomeScore());
        m.setAwayScore(dto.getAwayScore());
        m.setStatus(MatchStatus.PLAYED);
        return withEvents(m);
    }

    @Override
    @Transactional
    public MatchResponseDTO clearResult(Long tournamentId, Long matchId, AuthenticatedUser user) {
        editableTournament(tournamentId, user);
        MatchEntity m = findMatch(tournamentId, matchId);
        eventRepository.deleteAllByMatchId(matchId);
        m.setHomeScore(null);
        m.setAwayScore(null);
        m.setStatus(MatchStatus.SCHEDULED);
        return MatchResponseDTO.from(m, List.of());
    }

    private void editableTournament(Long tournamentId, AuthenticatedUser user) {
        TournamentEntity t = tournamentService.findManageableTournament(tournamentId, user);
        if (t.getStatus() == TournamentStatus.FINISHED) {
            throw new InvalidRequestException("El torneo ya terminó: los partidos no se pueden modificar.");
        }
    }

    private MatchEntity findMatch(Long tournamentId, Long matchId) {
        return matchRepository.findByIdAndTournamentId(matchId, tournamentId)
                .orElseThrow(() -> new EntityNotFoundException("Partido no encontrado."));
    }

    private MatchResponseDTO withEvents(MatchEntity m) {
        List<MatchEventDTO> events = eventRepository.findAllByMatchIdOrdered(m.getId()).stream()
                .map(MatchEventDTO::from).toList();
        return MatchResponseDTO.from(m, events);
    }

    private List<FixtureRoundDTO> buildFixture(TournamentEntity t) {
        List<TeamEntity> teams = teamRepository.findAllByTournamentIdOrderByNameAsc(t.getId());
        Map<Integer, List<MatchEntity>> byRound = new LinkedHashMap<>();
        for (MatchEntity m : matchRepository.findAllByTournamentIdOrderByRoundAscIdAsc(t.getId())) {
            byRound.computeIfAbsent(m.getRound(), r -> new ArrayList<>()).add(m);
        }
        List<FixtureRoundDTO> rounds = new ArrayList<>();
        byRound.forEach((round, matches) -> {
            Set<Long> playing = matches.stream()
                    .flatMap(m -> java.util.stream.Stream.of(m.getHomeTeam().getId(), m.getAwayTeam().getId()))
                    .collect(Collectors.toSet());
            List<TeamRefDTO> resting = teams.stream().filter(team -> !playing.contains(team.getId()))
                    .map(TeamRefDTO::from).toList();
            rounds.add(new FixtureRoundDTO(round,
                    matches.stream().map(m -> MatchResponseDTO.from(m, null)).toList(), resting));
        });
        return rounds;
    }
}
