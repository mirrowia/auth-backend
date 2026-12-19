package ar.mirrow.auth.application.exception.support;

/**
 * El usuario no puede realizar la operación sobre el reporte (403).
 */
public class SupportReportForbiddenException
        extends RuntimeException {

    public SupportReportForbiddenException(String message) {

        super(message);
    }
}
