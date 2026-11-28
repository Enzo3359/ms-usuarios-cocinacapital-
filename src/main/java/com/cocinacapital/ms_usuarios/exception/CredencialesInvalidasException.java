package com.cocinacapital.ms_usuarios.exception;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Correo o clave incorrectos");
    }
}
