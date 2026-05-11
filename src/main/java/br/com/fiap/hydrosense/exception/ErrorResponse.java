package br.com.fiap.hydrosense.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Classe para padronizar respostas de erro da API
 */
public record ErrorResponse(
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
        LocalDateTime timestamp,
        Integer status,
        String error,
        String message,
        String path,
        List<FieldValidationError> details
) {
    public ErrorResponse(Integer status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, null);
    }

    public ErrorResponse(Integer status, String error, String message, String path, List<FieldValidationError> details) {
        this(LocalDateTime.now(), status, error, message, path, details);
    }
}
