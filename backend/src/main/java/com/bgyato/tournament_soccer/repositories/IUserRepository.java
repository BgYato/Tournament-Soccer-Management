package com.bgyato.tournament_soccer.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.models.enums.Role;

@Repository
public interface IUserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(Role role);

    List<UserEntity> findAllByOrderByCreatedAtDesc();
}
