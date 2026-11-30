package com.bgyato.tournament_soccer.services.impl;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.ForbiddenOperationException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidRequestException;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentCreateDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentResponseDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentUpdateDTO;
import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.models.enums.Role;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import com.bgyato.tournament_soccer.repositories.IMatchRepository;
import com.bgyato.tournament_soccer.repositories.ITournamentRepository;
import com.bgyato.tournament_soccer.repositories.IUserRepository;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.ITournamentService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TournamentServiceImpl implements ITournamentService {

    private static final Set<TournamentStatus> PUBLIC_STATUSES =
            EnumSet.complementOf(EnumSet.of(TournamentStatus.DRAFT));

    private final ITournamentRepository tournamentRepository;
    private final IUserRepository userRepository;
    private final IMatchRepository matchRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TournamentResponseDTO> getPublicTournaments() {
        return tournamentRepository.findAllByStatusInOrderByCreatedAtDesc(PUBLIC_STATUSES).stream()
                .map(TournamentResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TournamentResponseDTO getPublicTournamentBySlug(String slug) {
        return TournamentResponseDTO.from(findPublicTournament(slug));
    }

    @Override
    public TournamentEntity findPublicTournament(String slug) {
        return tournamentRepository.findBySlugAndStatusIn(slug, PUBLIC_STATUSES)
                .orElseThrow(() -> new EntityNotFoundException("Torneo no encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TournamentResponseDTO> getManagedTournaments(AuthenticatedUser user) {
        List<TournamentEntity> tournaments = user.isSuperAdmin()
                ? tournamentRepository.findAllByOrderByCreatedAtDesc()
                : tournamentRepository.findAllByOrganizerIdOrderByCreatedAtDesc(user.id());
        return tournaments.stream().map(TournamentResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TournamentResponseDTO getManagedTournament(Long id, AuthenticatedUser user) {
        return TournamentResponseDTO.from(findManageable(id, user));
    }

    @Override
    @Transactional
    public TournamentResponseDTO createTournament(TournamentCreateDTO dto, AuthenticatedUser user) {
        Long organizerId = user.isSuperAdmin() && dto.getOrganizerId() != null ? dto.getOrganizerId() : user.id();
        UserEntity organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new EntityNotFoundException("Organizador no encontrado."));
        if (!organizer.getId().equals(user.id()) && organizer.getRole() != Role.ORGANIZER) {
            throw new InvalidRequestException("El usuario indicado no es un organizador.");
        }
        String name = dto.getName().trim();
        TournamentEntity tournament = tournamentRepository.save(TournamentEntity.builder()
                .organizer(organizer)
                .name(name)
                .slug(uniqueSlug(name))
                .modality(dto.getModality())
                .format(dto.getFormat())
                .status(TournamentStatus.DRAFT)
                .venue(blankToNull(dto.getVenue()))
                .startDate(dto.getStartDate())
                .build());
        return TournamentResponseDTO.from(tournament);
    }

    @Override
    @Transactional
    public TournamentResponseDTO updateTournament(Long id, TournamentUpdateDTO dto, AuthenticatedUser user) {
        TournamentEntity t = findManageable(id, user);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            t.setName(dto.getName().trim());
        }
        if (dto.getModality() != null) {
            t.setModality(dto.getModality());
        }
        if (dto.getFormat() != null) {
            if (t.getStatus() != TournamentStatus.DRAFT && dto.getFormat() != t.getFormat()) {
                throw new InvalidRequestException("El formato solo se puede cambiar mientras el torneo está en borrador.");
            }
            t.setFormat(dto.getFormat());
        }
        if (dto.getStatus() != null) {
            boolean preStart = dto.getStatus() == TournamentStatus.DRAFT || dto.getStatus() == TournamentStatus.REGISTRATION;
            if (preStart && dto.getStatus() != t.getStatus() && matchRepository.existsByTournamentId(t.getId())) {
                throw new InvalidRequestException("El torneo ya tiene fixture. Elimínalo antes de volver a inscripciones.");
            }
            t.setStatus(dto.getStatus());
        }
        if (dto.getVenue() != null) {
            t.setVenue(blankToNull(dto.getVenue()));
        }
        if (dto.getStartDate() != null) {
            t.setStartDate(dto.getStartDate());
        }
        return TournamentResponseDTO.from(t);
    }

    @Override
    @Transactional
    public void deleteTournament(Long id, AuthenticatedUser user) {
        TournamentEntity t = findManageable(id, user);
        if (!user.isSuperAdmin() && t.getStatus() != TournamentStatus.DRAFT) {
            throw new ForbiddenOperationException("Solo puedes eliminar torneos en borrador.");
        }
        tournamentRepository.delete(t);
    }

    @Override
    public TournamentEntity findManageableTournament(Long id, AuthenticatedUser user) {
        return findManageable(id, user);
    }

    /** Ownership rule: an ORGANIZER can only manage their own tournaments; SUPERADMIN can manage any. */
    private TournamentEntity findManageable(Long id, AuthenticatedUser user) {
        TournamentEntity t = tournamentRepository.findWithOrganizerById(id)
                .orElseThrow(() -> new EntityNotFoundException("Torneo no encontrado."));
        if (!user.isSuperAdmin() && !t.getOrganizer().getId().equals(user.id())) {
            // 404 instead of 403 so organizers cannot discover other organizers' tournament ids.
            throw new EntityNotFoundException("Torneo no encontrado.");
        }
        return t;
    }

    private String uniqueSlug(String name) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isEmpty()) {
            base = "torneo";
        }
        if (base.length() > 120) {
            base = base.substring(0, 120);
        }
        String slug = base;
        for (int i = 2; tournamentRepository.existsBySlug(slug); i++) {
            slug = base + "-" + i;
        }
        return slug;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
