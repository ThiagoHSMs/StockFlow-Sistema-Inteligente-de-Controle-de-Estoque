package com.stockflow.exception;

/** Lançada quando um recurso solicitado não é encontrado na base de dados. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
