package com.bgyato.tournament_soccer.models.dto.match;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FixtureGenerateDTO {
    /** Ida y vuelta. */
    private Boolean doubleRound;
    /** Optional: date of round 1; the next rounds follow every daysBetweenRounds days. */
    private LocalDate firstRoundDate;
    /** Optional kick-off time for every match (organizers adjust each one later). */
    private LocalTime defaultTime;
    @Min(value = 1, message = "Debe haber al menos 1 día entre jornadas.")
    @Max(value = 60, message = "No puede haber más de 60 días entre jornadas.")
    private Integer daysBetweenRounds;
    @Size(max = 160, message = "La sede no puede superar 160 caracteres.")
    private String venue;
}
