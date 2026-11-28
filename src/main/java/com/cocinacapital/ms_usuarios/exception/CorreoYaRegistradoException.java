package com.cocinacapital.ms_usuarios.exception;

public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException(String correo) {
        super("El correo " + correo + " ya está registrado");
    }
}
