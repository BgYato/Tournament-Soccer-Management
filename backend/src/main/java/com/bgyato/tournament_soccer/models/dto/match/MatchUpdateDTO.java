package com.bgyato.tournament_soccer.models.dto.match;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Size;
import lombok.*;

/** Schedule changes. Set clearSchedule to remove the date. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchUpdateDTO {
    private LocalDateTime scheduledAt;
    private Boolean clearSchedule;
    @Size(max = 160, message = "La sede no puede superar 160 caracteres.")
    private String venue;
}
