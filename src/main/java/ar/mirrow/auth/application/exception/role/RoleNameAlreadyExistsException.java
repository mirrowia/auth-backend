package ar.mirrow.auth.application.exception.role;

public class RoleNameAlreadyExistsException
        extends RuntimeException {

    public RoleNameAlreadyExistsException(
            String name
    ) {

        super(
                "El nombre de rol ya existe: "
                        + name
        );
    }
}