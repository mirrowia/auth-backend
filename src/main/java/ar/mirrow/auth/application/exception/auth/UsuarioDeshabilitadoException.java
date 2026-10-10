package ar.mirrow.auth.application.exception.auth;

public class UsuarioDeshabilitadoException extends RuntimeException {

    public UsuarioDeshabilitadoException() {
        super("Usuario deshabilitado");
    }
}