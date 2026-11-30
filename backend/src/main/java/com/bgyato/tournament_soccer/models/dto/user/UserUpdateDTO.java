package com.bgyato.tournament_soccer.models.dto.user;

import jakarta.validation.constraints.Size;
import lombok.*;

/** Partial update: null fields are left unchanged. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {
    @Size(min = 1, max = 120, message = "El nombre debe tener entre 1 y 120 caracteres.")
    private String name;
    private Boolean active;
}
