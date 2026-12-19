package ar.mirrow.auth.application.exception.support;

/**
 * El reporte no está en un estado que permita la operación (409).
 */
public class SupportReportStateException
        extends RuntimeException {

    public SupportReportStateException(String message) {

        super(message);
    }
}
