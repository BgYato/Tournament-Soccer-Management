package com.bgyato.tournament_soccer.models.dto.team;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/** Partial update: null fields are left unchanged; an empty string clears optional fields. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamUpdateDTO {
    @Size(min = 1, max = 80, message = "El nombre debe tener entre 1 y 80 caracteres.")
    private String name;
    @Pattern(regexp = "^[A-Za-z0-9]{2,4}$", message = "La abreviatura debe tener de 2 a 4 letras o números.")
    private String shortName;
    @Pattern(regexp = "^(#[0-9A-Fa-f]{6})?$", message = "El color debe tener el formato #RRGGBB.")
    private String color;
    @Size(max = 120, message = "El nombre del delegado no puede superar 120 caracteres.")
    private String delegateName;
    @Pattern(regexp = "^([0-9+ ()-]{7,30})?$", message = "Ingresa un teléfono válido.")
    private String delegatePhone;
}
