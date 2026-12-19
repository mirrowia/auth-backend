package ar.mirrow.auth.application.exception.support;

/**
 * Datos inválidos en la configuración de correo (400).
 */
public class MailConfigValidationException
        extends RuntimeException {

    public MailConfigValidationException(String message) {

        super(message);
    }
}
