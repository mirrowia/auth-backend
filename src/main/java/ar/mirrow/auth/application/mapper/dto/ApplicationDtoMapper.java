package ar.mirrow.auth.application.mapper.dto;

import ar.mirrow.auth.application.dto.application.ApplicationResponse;
import ar.mirrow.auth.domain.model.Application;
import org.springframework.stereotype.Component;

@Component
public class ApplicationDtoMapper {

    public ApplicationResponse toResponse(
            Application application
    ) {

        if (application == null) {
            return null;
        }

        return new ApplicationResponse(
                application.id(),
                application.name(),
                application.code(),
                application.description(),
                application.enabled(),
                application.createdAt()
        );
    }
}