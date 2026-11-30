package com.bgyato.tournament_soccer.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.MatchEntity;
import com.bgyato.tournament_soccer.models.enums.MatchStatus;

@Repository
public interface IMatchRepository extends JpaRepository<MatchEntity, Long> {

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    List<MatchEntity> findAllByTournamentIdOrderByRoundAscIdAsc(Long tournamentId);

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    List<MatchEntity> findAllByTournamentIdAndStatusOrderByRoundAscIdAsc(Long tournamentId, MatchStatus status);

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam", "tournament"})
    Optional<MatchEntity> findByIdAndTournamentId(Long id, Long tournamentId);

    boolean existsByTournamentId(Long tournamentId);

    boolean existsByTournamentIdAndStatus(Long tournamentId, MatchStatus status);

    @Query("select count(m) > 0 from MatchEntity m where m.homeTeam.id = :teamId or m.awayTeam.id = :teamId")
    boolean existsByTeamId(@Param("teamId") Long teamId);

    /** Events go away with their match through ON DELETE CASCADE. */
    @Modifying
    @Query("delete from MatchEntity m where m.tournament.id = :tournamentId")
    int deleteAllByTournamentId(@Param("tournamentId") Long tournamentId);
}
