package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.player.PlayerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerResponseDTO;
import com.bgyato.tournament_soccer.models.dto.player.PlayerUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;

public interface IPlayerService {

    List<PlayerResponseDTO> getPlayers(Long tournamentId, Long teamId, AuthenticatedUser user);

    PlayerResponseDTO createPlayer(Long tournamentId, Long teamId, PlayerCreateDTO dto, AuthenticatedUser user);

    PlayerResponseDTO updatePlayer(Long tournamentId, Long teamId, Long playerId, PlayerUpdateDTO dto,
            AuthenticatedUser user);

    void deletePlayer(Long tournamentId, Long teamId, Long playerId, AuthenticatedUser user);
}
