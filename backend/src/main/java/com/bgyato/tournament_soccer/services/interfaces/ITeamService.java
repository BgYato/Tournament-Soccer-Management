package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.team.TeamCreateDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamResponseDTO;
import com.bgyato.tournament_soccer.models.dto.team.TeamUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;

public interface ITeamService {

    List<TeamResponseDTO> getTeams(Long tournamentId, AuthenticatedUser user);

    /** Team with its full roster (including private data). */
    TeamResponseDTO getTeam(Long tournamentId, Long teamId, AuthenticatedUser user);

    TeamResponseDTO createTeam(Long tournamentId, TeamCreateDTO dto, AuthenticatedUser user);

    TeamResponseDTO updateTeam(Long tournamentId, Long teamId, TeamUpdateDTO dto, AuthenticatedUser user);

    void deleteTeam(Long tournamentId, Long teamId, AuthenticatedUser user);

    List<TeamResponseDTO> getPublicTeams(String tournamentSlug);

    /** Team with its active roster, without private data (documents, phones, birth dates). */
    TeamResponseDTO getPublicTeam(String tournamentSlug, Long teamId);
}
