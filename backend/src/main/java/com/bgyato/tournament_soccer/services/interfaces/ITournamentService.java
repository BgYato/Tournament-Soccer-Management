package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.tournament.TournamentCreateDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentResponseDTO;
import com.bgyato.tournament_soccer.models.dto.tournament.TournamentUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;

public interface ITournamentService {

    /** Public listing: every tournament that is not a DRAFT. */
    List<TournamentResponseDTO> getPublicTournaments();

    TournamentResponseDTO getPublicTournamentBySlug(String slug);

    /** SUPERADMIN gets every tournament; ORGANIZER only their own. */
    List<TournamentResponseDTO> getManagedTournaments(AuthenticatedUser user);

    TournamentResponseDTO getManagedTournament(Long id, AuthenticatedUser user);

    TournamentResponseDTO createTournament(TournamentCreateDTO dto, AuthenticatedUser user);

    TournamentResponseDTO updateTournament(Long id, TournamentUpdateDTO dto, AuthenticatedUser user);

    void deleteTournament(Long id, AuthenticatedUser user);
}
