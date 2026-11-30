package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.match.FixtureGenerateDTO;
import com.bgyato.tournament_soccer.models.dto.match.FixtureRoundDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchResponseDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchResultDTO;
import com.bgyato.tournament_soccer.models.dto.match.MatchUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;

public interface IMatchService {

    List<FixtureRoundDTO> getFixture(Long tournamentId, AuthenticatedUser user);

    List<FixtureRoundDTO> getPublicFixture(String slug);

    MatchResponseDTO getMatch(Long tournamentId, Long matchId, AuthenticatedUser user);

    MatchResponseDTO getPublicMatch(String slug, Long matchId);

    /** Builds the round-robin calendar and moves the tournament to IN_PROGRESS. */
    List<FixtureRoundDTO> generateFixture(Long tournamentId, FixtureGenerateDTO dto, AuthenticatedUser user);

    /** Only while no match has been played. The tournament goes back to REGISTRATION. */
    void deleteFixture(Long tournamentId, AuthenticatedUser user);

    MatchResponseDTO updateMatch(Long tournamentId, Long matchId, MatchUpdateDTO dto, AuthenticatedUser user);

    MatchResponseDTO saveResult(Long tournamentId, Long matchId, MatchResultDTO dto, AuthenticatedUser user);

    MatchResponseDTO clearResult(Long tournamentId, Long matchId, AuthenticatedUser user);
}
