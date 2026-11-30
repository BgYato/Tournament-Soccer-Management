package com.bgyato.tournament_soccer.models.dto.player;

import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.enums.PlayerPosition;
import jakarta.validation.constraints.*;
import lombok.*;

/** Partial update: null fields are left unchanged. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerUpdateDTO {
    @Size(min = 1, max = 60, message = "El nombre debe tener entre 1 y 60 caracteres.")
    private String firstName;
    @Size(min = 1, max = 60, message = "El apellido debe tener entre 1 y 60 caracteres.")
    private String lastName;
    @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$", message = "El documento debe tener entre 4 y 20 letras, números o guiones.")
    private String documentNumber;
    @Min(value = 0, message = "El número de camiseta va de 0 a 99.")
    @Max(value = 99, message = "El número de camiseta va de 0 a 99.")
    private Integer shirtNumber;
    private PlayerPosition position;
    @Past(message = "La fecha de nacimiento debe estar en el pasado.")
    private LocalDate birthDate;
    private Boolean active;
}
