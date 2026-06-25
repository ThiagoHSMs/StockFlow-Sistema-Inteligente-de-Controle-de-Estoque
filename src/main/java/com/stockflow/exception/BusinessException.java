package com.stockflow.exception;

/** Exceção genérica para violações de regras de negócio do domínio. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
