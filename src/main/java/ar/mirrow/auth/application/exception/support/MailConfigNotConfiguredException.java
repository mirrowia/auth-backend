package ar.mirrow.auth.application.exception.support;

public class MailConfigNotConfiguredException
        extends RuntimeException {

    public MailConfigNotConfiguredException() {

        super("La cuenta de correo que envía los reportes no está configurada (tabla mail_config)");
    }
}
