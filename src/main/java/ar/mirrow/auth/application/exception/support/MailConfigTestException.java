package ar.mirrow.auth.application.exception.support;

/**
 * Falló el envío del correo de prueba (502): el servidor SMTP
 * rechazó la conexión o las credenciales.
 */
public class MailConfigTestException
        extends RuntimeException {

    public MailConfigTestException(String detail) {

        super("No se pudo enviar el correo de prueba: " + detail);
    }
}
