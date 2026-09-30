package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;

import java.util.List;

public interface UserApplicationRoleRepository {

    List<UserApplicationRole> findByUserId(
            Long userId
    );

    List<UserApplicationRole> findByApplicationId(
            Long applicationId
    );

    List<UserApplicationRole> findByUserIdAndApplicationId(
            Long userId,
            Long applicationId
    );

    boolean exists(
            Long userId,
            Long applicationId,
            Long roleId
    );

    UserApplicationRole save(
            UserApplicationRole userApplicationRole
    );

    void delete(
            Long userId,
            Long applicationId,
            Long roleId
    );

    List<UserApplicationRoleDetail>
    findDetailsByUserId(
            Long userId
    );

    List<UserApplicationRoleDetail>
    findDetailsByApplicationId(
            Long applicationId
    );
}