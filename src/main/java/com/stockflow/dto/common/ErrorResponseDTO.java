package com.stockflow.dto.common;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato padronizado de resposta de erro retornado pela API
 * em todos os cenários tratados pelo {@link com.stockflow.exception.GlobalExceptionHandler}.
 */
public record ErrorResponseDTO(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
) {
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, null);
    }

    public ErrorResponseDTO(int status, String error, String message, String path, Map<String, String> validationErrors) {
        this(LocalDateTime.now(), status, error, message, path, validationErrors);
    }
}
