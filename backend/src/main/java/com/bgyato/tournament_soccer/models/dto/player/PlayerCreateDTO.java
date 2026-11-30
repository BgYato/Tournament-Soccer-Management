package com.bgyato.tournament_soccer.models.dto.player;

import java.time.LocalDate;

import com.bgyato.tournament_soccer.models.enums.PlayerPosition;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerCreateDTO {
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 60, message = "El nombre no puede superar 60 caracteres.")
    private String firstName;
    @NotBlank(message = "El apellido es obligatorio.")
    @Size(max = 60, message = "El apellido no puede superar 60 caracteres.")
    private String lastName;
    @NotBlank(message = "El documento es obligatorio.")
    @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$", message = "El documento debe tener entre 4 y 20 letras, números o guiones.")
    private String documentNumber;
    @NotNull(message = "El número de camiseta es obligatorio.")
    @Min(value = 0, message = "El número de camiseta va de 0 a 99.")
    @Max(value = 99, message = "El número de camiseta va de 0 a 99.")
    private Integer shirtNumber;
    private PlayerPosition position;
    @Past(message = "La fecha de nacimiento debe estar en el pasado.")
    private LocalDate birthDate;
}
