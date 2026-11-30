package com.bgyato.tournament_soccer.exceptions;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorInfo {
    private String code;
    private String timestamp;
    private String description;
    private String exception;
    /** Field-level validation errors (field -> message), only for code 1001. */
    private Map<String, String> fields;
}
