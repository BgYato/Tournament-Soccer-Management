package com.bgyato.tournament_soccer.models.dto.match;

import com.bgyato.tournament_soccer.models.enums.MatchEventType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEventInputDTO {
    @NotNull(message = "Cada evento necesita un jugador.")
    private Long playerId;
    @NotNull(message = "Cada evento necesita un tipo.")
    private MatchEventType type;
    @Min(value = 0, message = "El minuto no puede ser negativo.")
    @Max(value = 150, message = "El minuto no puede superar 150.")
    private Integer minute;
}
