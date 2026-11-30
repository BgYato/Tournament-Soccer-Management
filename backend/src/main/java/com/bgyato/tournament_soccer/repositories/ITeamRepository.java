package com.bgyato.tournament_soccer.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.TeamEntity;

@Repository
public interface ITeamRepository extends JpaRepository<TeamEntity, Long> {

    List<TeamEntity> findAllByTournamentIdOrderByNameAsc(Long tournamentId);

    Optional<TeamEntity> findByIdAndTournamentId(Long id, Long tournamentId);

    boolean existsByTournamentIdAndNameIgnoreCase(Long tournamentId, String name);

    boolean existsByTournamentIdAndNameIgnoreCaseAndIdNot(Long tournamentId, String name, Long id);

    /** Rows of [teamId, activePlayerCount] for every team of the tournament that has players. */
    @Query("select p.team.id, count(p) from PlayerEntity p where p.team.tournament.id = :tournamentId "
            + "and p.active = true group by p.team.id")
    List<Object[]> countActivePlayersByTeam(@Param("tournamentId") Long tournamentId);
}
