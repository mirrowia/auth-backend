package ar.mirrow.auth.application.exception.user;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("El email ya existe: " + email);
    }
}