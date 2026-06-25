package com.stockflow.exception;

/** Lançada ao tentar cadastrar um usuário com username ou e-mail já existentes. */
public class UsuarioDuplicadoException extends RuntimeException {
    public UsuarioDuplicadoException(String message) {
        super(message);
    }
}
