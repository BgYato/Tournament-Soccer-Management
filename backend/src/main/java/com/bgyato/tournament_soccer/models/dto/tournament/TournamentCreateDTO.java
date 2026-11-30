package com.bgyato.tournament_soccer.models.dto.tournament;

import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.enums.TournamentFormat;
import com.bgyato.tournament_soccer.models.enums.TournamentModality;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TournamentCreateDTO {
    @NotBlank(message = "El nombre del torneo es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
    private String name;
    @NotNull(message = "La modalidad es obligatoria.")
    private TournamentModality modality;
    @NotNull(message = "El formato es obligatorio.")
    private TournamentFormat format;
    @Size(max = 160, message = "La sede no puede superar 160 caracteres.")
    private String venue;
    private LocalDate startDate;
    /** Only honored when the caller is SUPERADMIN: creates the tournament on behalf of that organizer. */
    private Long organizerId;
}
