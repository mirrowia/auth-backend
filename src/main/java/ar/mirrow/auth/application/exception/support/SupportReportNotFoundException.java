package ar.mirrow.auth.application.exception.support;

public class SupportReportNotFoundException
        extends RuntimeException {

    public SupportReportNotFoundException(Long id) {

        super("Reporte no encontrado con id: " + id);
    }

    public SupportReportNotFoundException(Long reportId, Long attachmentId) {

        super(
                "Adjunto " + attachmentId
                        + " no encontrado en el reporte " + reportId
        );
    }
}
