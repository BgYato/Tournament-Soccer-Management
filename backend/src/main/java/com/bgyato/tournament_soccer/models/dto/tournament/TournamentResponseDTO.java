package com.bgyato.tournament_soccer.models.dto.tournament;

import java.time.Instant;
import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.entities.TournamentEntity;
import com.bgyato.tournament_soccer.models.enums.TournamentFormat;
import com.bgyato.tournament_soccer.models.enums.TournamentModality;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class TournamentResponseDTO {
    private final Long id;
    private final String name;
    private final String slug;
    private final TournamentModality modality;
    private final TournamentFormat format;
    private final TournamentStatus status;
    private final String venue;
    private final LocalDate startDate;
    private final Long organizerId;
    private final String organizerName;
    private final Instant createdAt;

    public static TournamentResponseDTO from(TournamentEntity t) {
        return TournamentResponseDTO.builder()
                .id(t.getId())
                .name(t.getName())
                .slug(t.getSlug())
                .modality(t.getModality())
                .format(t.getFormat())
                .status(t.getStatus())
                .venue(t.getVenue())
                .startDate(t.getStartDate())
                .organizerId(t.getOrganizer().getId())
                .organizerName(t.getOrganizer().getName())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
