package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.RefreshTokenMapper;
import ar.mirrow.auth.domain.model.RefreshToken;
import ar.mirrow.auth.domain.repository.RefreshTokenRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.RefreshTokenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepositoryImpl
        implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    private final ApplicationJpaRepository applicationJpaRepository;

    private final UserJpaRepository userJpaRepository;

    private final RefreshTokenMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByTokenHash(
            String tokenHash
    ) {

        return jpaRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public RefreshToken save(
            RefreshToken refreshToken
    ) {

        var user =
                userJpaRepository
                        .findById(refreshToken.userId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado: "
                                                + refreshToken.userId()
                                )
                        );

        var application =
                applicationJpaRepository
                        .findById(refreshToken.applicationId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Aplicación no encontrada: "
                                                + refreshToken.applicationId()
                                )
                        );

        RefreshTokenEntity entity =
                mapper.toEntity(refreshToken);

        entity.setUser(user);
        entity.setApplication(application);

        RefreshTokenEntity saved =
                jpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void revokeByTokenHash(
            String tokenHash
    ) {

        jpaRepository.revokeByTokenHash(tokenHash);
    }

    @Override
    @Transactional
    public void revokeAllByUserId(
            Long userId
    ) {

        jpaRepository.revokeAllByUserId(userId);
    }
}