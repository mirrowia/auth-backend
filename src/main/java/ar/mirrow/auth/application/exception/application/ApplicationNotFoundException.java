package ar.mirrow.auth.application.exception.application;

public class ApplicationNotFoundException
        extends RuntimeException {

    public ApplicationNotFoundException(Long id) {

        super(
                "Aplicación no encontrada con id: "
                        + id
        );
    }

    public ApplicationNotFoundException(String code) {

        super(
                "Aplicación no encontrada con código: "
                        + code
        );
    }
}
