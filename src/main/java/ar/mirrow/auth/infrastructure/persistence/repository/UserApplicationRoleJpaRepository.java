package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.UserApplicationRoleEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.UserApplicationRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserApplicationRoleJpaRepository
        extends JpaRepository<
        UserApplicationRoleEntity,
        UserApplicationRoleId
        > {

    List<UserApplicationRoleEntity>
    findByUserId(Long userId);

    List<UserApplicationRoleEntity>
    findByApplicationId(Long applicationId);

    List<UserApplicationRoleEntity>
    findByUserIdAndApplicationId(
            Long userId,
            Long applicationId
    );

    boolean existsByUserIdAndApplicationIdAndRoleId(
            Long userId,
            Long applicationId,
            Long roleId
    );
}