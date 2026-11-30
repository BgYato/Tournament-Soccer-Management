package com.bgyato.tournament_soccer.models.entities;

import java.time.Instant;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournament_id", nullable = false)
    private TournamentEntity tournament;

    @Column(nullable = false, length = 80)
    private String name;

    /** Up to 4 uppercase letters shown on scoreboards (e.g. "RAY"). */
    @Column(name = "short_name", nullable = false, length = 4)
    private String shortName;

    /** Jersey color as #RRGGBB. */
    @Column(length = 7)
    private String color;

    @Column(name = "delegate_name", length = 120)
    private String delegateName;

    @Column(name = "delegate_phone", length = 30)
    private String delegatePhone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
