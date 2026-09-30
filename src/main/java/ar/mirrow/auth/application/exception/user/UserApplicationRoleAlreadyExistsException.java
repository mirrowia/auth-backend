package ar.mirrow.auth.application.exception.user;

public class UserApplicationRoleAlreadyExistsException
        extends RuntimeException {

    public UserApplicationRoleAlreadyExistsException(
            Long userId,
            Long applicationId,
            Long roleId
    ) {
        super(
                "La relación usuario/aplicación/rol ya existe: "
                        + "usuario=" + userId
                        + ", aplicación=" + applicationId
                        + ", rol=" + roleId
        );
    }
}