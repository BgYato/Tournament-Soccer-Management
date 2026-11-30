package com.bgyato.tournament_soccer.models.entities;

import java.time.Instant;
import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.enums.PlayerPosition;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private TeamEntity team;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    /** Identity document. Never exposed by public endpoints. */
    @Column(name = "document_number", nullable = false, length = 20)
    private String documentNumber;

    @Column(name = "shirt_number", nullable = false)
    private Integer shirtNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PlayerPosition position;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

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
