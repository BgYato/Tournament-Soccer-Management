package com.bgyato.tournament_soccer.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.MatchEventEntity;
import com.bgyato.tournament_soccer.models.enums.MatchEventType;

@Repository
public interface IMatchEventRepository extends JpaRepository<MatchEventEntity, Long> {

    @Query("select e from MatchEventEntity e join fetch e.player join fetch e.team where e.match.id = :matchId "
            + "order by case when e.minute is null then 1 else 0 end, e.minute, e.id")
    List<MatchEventEntity> findAllByMatchIdOrdered(@Param("matchId") Long matchId);

    @Modifying
    @Query("delete from MatchEventEntity e where e.match.id = :matchId")
    int deleteAllByMatchId(@Param("matchId") Long matchId);

    boolean existsByPlayerId(Long playerId);

    /** Rows of [playerId, firstName, lastName, teamId, count] for one event type, most first. */
    @Query("select e.player.id, e.player.firstName, e.player.lastName, e.team.id, count(e) "
            + "from MatchEventEntity e where e.match.tournament.id = :tournamentId and e.type = :type "
            + "group by e.player.id, e.player.firstName, e.player.lastName, e.team.id "
            + "order by count(e) desc, e.player.lastName asc")
    List<Object[]> countByPlayer(@Param("tournamentId") Long tournamentId, @Param("type") MatchEventType type);
}
