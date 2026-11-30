package com.bgyato.tournament_soccer.models.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamCreateDTO {
    @NotBlank(message = "El nombre del equipo es obligatorio.")
    @Size(max = 80, message = "El nombre no puede superar 80 caracteres.")
    private String name;
    /** Optional: derived from the name when missing. */
    @Pattern(regexp = "^[A-Za-z0-9]{2,4}$", message = "La abreviatura debe tener de 2 a 4 letras o números.")
    private String shortName;
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener el formato #RRGGBB.")
    private String color;
    @Size(max = 120, message = "El nombre del delegado no puede superar 120 caracteres.")
    private String delegateName;
    @Pattern(regexp = "^[0-9+ ()-]{7,30}$", message = "Ingresa un teléfono válido.")
    private String delegatePhone;
}
