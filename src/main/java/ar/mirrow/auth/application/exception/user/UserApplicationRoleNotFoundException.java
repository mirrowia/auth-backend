package ar.mirrow.auth.application.exception.user;

public class UserApplicationRoleNotFoundException
        extends RuntimeException {

    public UserApplicationRoleNotFoundException(
            Long userId,
            Long applicationId,
            Long roleId
    ) {
        super(
                "No existe la relación usuario/aplicación/rol: "
                        + "usuario=" + userId
                        + ", aplicación=" + applicationId
                        + ", rol=" + roleId
        );
    }
}