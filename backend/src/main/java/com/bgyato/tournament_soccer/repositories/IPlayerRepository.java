package com.bgyato.tournament_soccer.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.PlayerEntity;

@Repository
public interface IPlayerRepository extends JpaRepository<PlayerEntity, Long> {

    List<PlayerEntity> findAllByTeamIdOrderByShirtNumberAsc(Long teamId);

    List<PlayerEntity> findAllByTeamIdAndActiveTrueOrderByShirtNumberAsc(Long teamId);

    Optional<PlayerEntity> findByIdAndTeamId(Long id, Long teamId);

    boolean existsByTeamIdAndShirtNumber(Long teamId, Integer shirtNumber);

    boolean existsByTeamIdAndShirtNumberAndIdNot(Long teamId, Integer shirtNumber, Long id);

    /** A person can only be registered in one team per tournament. */
    @Query("select p from PlayerEntity p join fetch p.team t where t.tournament.id = :tournamentId "
            + "and p.documentNumber = :document")
    Optional<PlayerEntity> findInTournamentByDocument(@Param("tournamentId") Long tournamentId,
            @Param("document") String documentNumber);
}
