package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.match.ScorerDTO;
import com.bgyato.tournament_soccer.models.dto.match.StandingRowDTO;

public interface IStandingsService {

    List<StandingRowDTO> getPublicStandings(String slug);

    List<ScorerDTO> getPublicScorers(String slug);
}
