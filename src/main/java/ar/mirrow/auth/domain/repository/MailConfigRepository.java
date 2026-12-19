package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.MailConfig;

import java.util.Optional;

public interface MailConfigRepository {

    Optional<MailConfig> find();

    MailConfig save(MailConfig mailConfig);
}
