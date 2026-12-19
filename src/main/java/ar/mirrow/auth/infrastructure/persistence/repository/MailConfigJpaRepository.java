package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.MailConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MailConfigJpaRepository
        extends JpaRepository<MailConfigEntity, Short> {
}
