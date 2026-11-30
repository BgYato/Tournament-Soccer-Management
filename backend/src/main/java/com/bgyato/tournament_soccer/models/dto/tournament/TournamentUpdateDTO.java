package com.bgyato.tournament_soccer.models.dto.tournament;

import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.enums.TournamentFormat;
import com.bgyato.tournament_soccer.models.enums.TournamentModality;
import com.bgyato.tournament_soccer.models.enums.TournamentStatus;
import jakarta.validation.constraints.Size;
import lombok.*;

/** Partial update: null fields are left unchanged. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TournamentUpdateDTO {
    @Size(min = 1, max = 120, message = "El nombre debe tener entre 1 y 120 caracteres.")
    private String name;
    private TournamentModality modality;
    private TournamentFormat format;
    private TournamentStatus status;
    @Size(max = 160, message = "La sede no puede superar 160 caracteres.")
    private String venue;
    private LocalDate startDate;
}
