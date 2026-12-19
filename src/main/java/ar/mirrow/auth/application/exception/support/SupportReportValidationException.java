package ar.mirrow.auth.application.exception.support;

/**
 * Datos inválidos al crear o revisar un reporte (400).
 */
public class SupportReportValidationException
        extends RuntimeException {

    public SupportReportValidationException(String message) {

        super(message);
    }
}
