package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.UserReleaseSeen;

import java.util.List;
import java.util.Optional;

public interface UserReleaseSeenRepository {

    List<UserReleaseSeen> findAllByUserId(Long userId);

    Optional<UserReleaseSeen> findByUserIdAndApplicationId(
            Long userId,
            Long applicationId
    );

    UserReleaseSeen save(UserReleaseSeen userReleaseSeen);
}
