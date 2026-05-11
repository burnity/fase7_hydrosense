package br.com.fiap.hydrosense.exception;

/**
 * Representa um erro de validacao de campo individual (campo, mensagem)
 */
public record FieldValidationError(
        String field,
        String message
) {}
