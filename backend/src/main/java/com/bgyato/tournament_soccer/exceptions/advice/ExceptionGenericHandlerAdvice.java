package com.bgyato.tournament_soccer.exceptions.advice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bgyato.tournament_soccer.exceptions.ErrorInfo;
import com.bgyato.tournament_soccer.exceptions.commons.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ExceptionGenericHandlerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorInfo> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        String description = fields.values().stream().findFirst().orElse("Los datos enviados no son válidos.");
        ErrorInfo body = info("1001", description, ex);
        body.setFields(fields);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorInfo> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.debug("Unreadable request body: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "1001", "El cuerpo de la petición no es válido.", ex);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorInfo> handleInvalidRequest(InvalidRequestException ex) {
        return build(HttpStatus.BAD_REQUEST, "1013", ex.getMessage(), ex);
    }

    @ExceptionHandler(EntityAlreadyExistsException.class)
    public ResponseEntity<ErrorInfo> handleEntityAlreadyExists(EntityAlreadyExistsException ex) {
        return build(HttpStatus.CONFLICT, "1002", ex.getMessage(), ex);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorInfo> handleEntityNotFound(EntityNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "1003", ex.getMessage(), ex);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorInfo> handleBadCredentials(BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, "1005", ex.getMessage(), ex);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorInfo> handleInvalidToken(InvalidTokenException ex) {
        return build(HttpStatus.UNAUTHORIZED, "3001", ex.getMessage(), ex);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErrorInfo> handleForbiddenOperation(ForbiddenOperationException ex) {
        return build(HttpStatus.FORBIDDEN, "3002", ex.getMessage(), ex);
    }

    /** Also covers AuthorizationDeniedException thrown by @PreAuthorize. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorInfo> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "3002", "No tienes permisos para realizar esta acción.", ex);
    }

    /** Spring MVC exceptions that already carry a status (404 route, 405, missing param...). */
    @ExceptionHandler(org.springframework.web.ErrorResponseException.class)
    public ResponseEntity<ErrorInfo> handleSpringErrorResponse(org.springframework.web.ErrorResponseException ex) {
        return fromErrorResponse(ex, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorInfo> handleUnexpected(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            return fromErrorResponse(errorResponse, ex);
        }
        log.error("Unhandled error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "9999",
                "Ocurrió un error inesperado. Intenta de nuevo más tarde.", ex);
    }

    private ResponseEntity<ErrorInfo> fromErrorResponse(ErrorResponse errorResponse, Exception ex) {
        HttpStatusCode status = errorResponse.getStatusCode();
        String detail = errorResponse.getBody().getDetail();
        return ResponseEntity.status(status).body(info(String.valueOf(status.value()),
                detail != null ? detail : "La petición no se pudo procesar.", ex));
    }

    private static ResponseEntity<ErrorInfo> build(HttpStatus status, String code, String description, Exception ex) {
        return ResponseEntity.status(status).body(info(code, description, ex));
    }

    private static ErrorInfo info(String code, String description, Exception ex) {
        return ErrorInfo.builder()
                .code(code)
                .timestamp(String.valueOf(LocalDateTime.now()))
                .description(description)
                .exception(ex.getClass().getSimpleName())
                .build();
    }
}
