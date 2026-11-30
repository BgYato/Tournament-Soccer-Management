package com.bgyato.tournament_soccer.models.dto.match;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/** Final score plus optional events. Recorded goals may be fewer than the score (unknown scorers). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResultDTO {
    @NotNull(message = "Los goles del local son obligatorios.")
    @Min(value = 0, message = "Los goles no pueden ser negativos.")
    @Max(value = 99, message = "Máximo 99 goles.")
    private Integer homeScore;
    @NotNull(message = "Los goles del visitante son obligatorios.")
    @Min(value = 0, message = "Los goles no pueden ser negativos.")
    @Max(value = 99, message = "Máximo 99 goles.")
    private Integer awayScore;
    @Valid
    @Size(max = 80, message = "Demasiados eventos para un partido.")
    @Builder.Default
    private List<MatchEventInputDTO> events = new ArrayList<>();
}
