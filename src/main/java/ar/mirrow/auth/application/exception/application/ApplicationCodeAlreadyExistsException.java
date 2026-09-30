package ar.mirrow.auth.application.exception.application;

public class ApplicationCodeAlreadyExistsException
        extends RuntimeException {

    public ApplicationCodeAlreadyExistsException(
            String code
    ) {

        super(
                "El código de aplicación ya existe: "
                        + code
        );
    }
}