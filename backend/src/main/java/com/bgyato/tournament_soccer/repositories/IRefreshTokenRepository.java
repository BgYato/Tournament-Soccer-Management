package com.bgyato.tournament_soccer.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bgyato.tournament_soccer.models.entities.RefreshTokenEntity;

@Repository
public interface IRefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {

    @Query("select t from RefreshTokenEntity t join fetch t.user where t.tokenHash = :hash")
    Optional<RefreshTokenEntity> findByTokenHash(@Param("hash") String tokenHash);

    @Modifying
    @Query("update RefreshTokenEntity t set t.revoked = true where t.user.id = :userId and t.revoked = false")
    int revokeAllByUserId(@Param("userId") Long userId);
}
