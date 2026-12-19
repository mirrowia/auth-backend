package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.domain.model.MailConfig;
import ar.mirrow.auth.domain.repository.MailConfigRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.MailConfigEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MailConfigRepositoryImpl
        implements MailConfigRepository {

    private final MailConfigJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<MailConfig> find() {

        return jpaRepository.findById(MailConfigEntity.SINGLE_ROW_ID)
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public MailConfig save(
            MailConfig mailConfig
    ) {

        MailConfigEntity entity =
                jpaRepository.findById(MailConfigEntity.SINGLE_ROW_ID)
                        .orElseGet(() -> {
                            MailConfigEntity created = new MailConfigEntity();
                            created.setId(MailConfigEntity.SINGLE_ROW_ID);
                            return created;
                        });

        entity.setHost(mailConfig.host());
        entity.setPort(mailConfig.port());
        entity.setUsername(mailConfig.username());
        entity.setPassword(mailConfig.encryptedPassword());
        entity.setUpdatedAt(mailConfig.updatedAt());

        return toDomain(jpaRepository.save(entity));
    }

    private MailConfig toDomain(
            MailConfigEntity entity
    ) {

        return new MailConfig(
                entity.getHost(),
                entity.getPort(),
                entity.getUsername(),
                entity.getPassword(),
                entity.getUpdatedAt()
        );
    }
}
