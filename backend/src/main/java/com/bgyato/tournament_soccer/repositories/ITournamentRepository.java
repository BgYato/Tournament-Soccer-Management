package com.bgyato.tournament_soccer.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;

@Repository
public interface ITournamentRepository extends JpaRepository<TournamentEntity, Long> {

    @EntityGraph(attributePaths = "organizer")
    List<TournamentEntity> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "organizer")
    List<TournamentEntity> findAllByOrganizerIdOrderByCreatedAtDesc(Long organizerId);

    @EntityGraph(attributePaths = "organizer")
    List<TournamentEntity> findAllByStatusInOrderByCreatedAtDesc(Collection<TournamentStatus> statuses);

    @EntityGraph(attributePaths = "organizer")
    Optional<TournamentEntity> findWithOrganizerById(Long id);

    @EntityGraph(attributePaths = "organizer")
    Optional<TournamentEntity> findBySlugAndStatusIn(String slug, Collection<TournamentStatus> statuses);

    boolean existsBySlug(String slug);
}
