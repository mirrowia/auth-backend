package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.UserReleaseSeenMapper;
import ar.mirrow.auth.domain.model.UserReleaseSeen;
import ar.mirrow.auth.domain.repository.UserReleaseSeenRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.UserReleaseSeenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserReleaseSeenRepositoryImpl
        implements UserReleaseSeenRepository {

    private final UserReleaseSeenJpaRepository jpaRepository;

    private final ApplicationJpaRepository applicationJpaRepository;

    private final UserJpaRepository userJpaRepository;

    private final UserReleaseSeenMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserReleaseSeen> findAllByUserId(
            Long userId
    ) {

        return jpaRepository.findAllByUserId(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserReleaseSeen> findByUserIdAndApplicationId(
            Long userId,
            Long applicationId
    ) {

        return jpaRepository
                .findByUserIdAndApplicationId(userId, applicationId)
                .map(mapper::toDomain);
    }

    /**
     * Crea o actualiza la última versión vista por el usuario
     * para la aplicación (una fila por usuario y aplicación).
     */
    @Override
    @Transactional
    public UserReleaseSeen save(
            UserReleaseSeen userReleaseSeen
    ) {

        UserReleaseSeenEntity entity =
                jpaRepository
                        .findByUserIdAndApplicationId(
                                userReleaseSeen.userId(),
                                userReleaseSeen.applicationId()
                        )
                        .orElseGet(() -> {

                            UserReleaseSeenEntity created =
                                    new UserReleaseSeenEntity();

                            created.setUser(
                                    userJpaRepository
                                            .findById(userReleaseSeen.userId())
                                            .orElseThrow(() ->
                                                    new IllegalArgumentException(
                                                            "Usuario no encontrado: "
                                                                    + userReleaseSeen.userId()
                                                    )
                                            )
                            );

                            created.setApplication(
                                    applicationJpaRepository
                                            .findById(userReleaseSeen.applicationId())
                                            .orElseThrow(() ->
                                                    new IllegalArgumentException(
                                                            "Aplicación no encontrada: "
                                                                    + userReleaseSeen.applicationId()
                                                    )
                                            )
                            );

                            return created;
                        });

        entity.setLastSeenVersion(userReleaseSeen.lastSeenVersion());
        entity.setSeenAt(userReleaseSeen.seenAt());

        return mapper.toDomain(
                jpaRepository.save(entity)
        );
    }
}
