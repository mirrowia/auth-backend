package ar.mirrow.auth.application.exception.role;

public class RoleNotFoundException
        extends RuntimeException {

    public RoleNotFoundException(Long id) {

        super(
                "Rol no encontrado con id: "
                        + id
        );
    }
}
