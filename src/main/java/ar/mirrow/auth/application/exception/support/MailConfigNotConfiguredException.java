package ar.mirrow.auth.application.exception.support;

public class MailConfigNotConfiguredException
        extends RuntimeException {

    public MailConfigNotConfiguredException() {

        super("La cuenta de correo no está configurada: un SUPERADMIN debe cargarla en Administración → Cuenta de correo");
    }
}
