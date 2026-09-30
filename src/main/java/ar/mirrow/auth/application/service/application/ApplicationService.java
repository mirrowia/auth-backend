package ar.mirrow.auth.application.service.application;

import ar.mirrow.auth.application.dto.application.ApplicationCreateRequest;
import ar.mirrow.auth.application.dto.application.ApplicationResponse;
import ar.mirrow.auth.application.dto.application.ApplicationUpdateRequest;
import ar.mirrow.auth.application.exception.application.ApplicationCodeAlreadyExistsException;
import ar.mirrow.auth.application.exception.application.ApplicationNotFoundException;
import ar.mirrow.auth.application.mapper.dto.ApplicationDtoMapper;
import ar.mirrow.auth.domain.model.Application;
import ar.mirrow.auth.domain.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationDtoMapper applicationDtoMapper;

    public ApplicationResponse create(
            ApplicationCreateRequest request
    ) {

        validateCodeNotExists(
                request.code()
        );

        LocalDateTime now =
                LocalDateTime.now();

        Application application =
                new Application(
                        null,
                        request.name(),
                        request.code(),
                        request.description(),
                        request.enabled(),
                        now
                );

        Application savedApplication =
                applicationRepository.save(
                        application
                );

        return applicationDtoMapper.toResponse(
                savedApplication
        );
    }

    public List<ApplicationResponse> findAll() {

        return applicationRepository.findAll()
                .stream()
                .map(applicationDtoMapper::toResponse)
                .toList();
    }

    public ApplicationResponse findById(Long id) {

        Application application =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new ApplicationNotFoundException(id)
                        );

        return applicationDtoMapper.toResponse(
                application
        );
    }

    public List<ApplicationResponse> findAllEnabled() {

        return applicationRepository.findAllEnabled()
                .stream()
                .map(applicationDtoMapper::toResponse)
                .toList();
    }

    public ApplicationResponse update(
            Long id,
            ApplicationUpdateRequest request
    ) {

        Application existingApplication =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new ApplicationNotFoundException(id)
                        );

        if (request.code() != null
                && !request.code()
                .equals(existingApplication.code())) {

            validateCodeNotExists(
                    request.code()
            );
        }

        Application updatedApplication =
                new Application(

                        existingApplication.id(),

                        request.name() != null
                                ? request.name()
                                : existingApplication.name(),

                        request.code() != null
                                ? request.code()
                                : existingApplication.code(),

                        request.description() != null
                                ? request.description()
                                : existingApplication.description(),

                        request.enabled() != null
                                ? request.enabled()
                                : existingApplication.enabled(),

                        existingApplication.createdAt()
                );

        Application savedApplication =
                applicationRepository.save(
                        updatedApplication
                );

        return applicationDtoMapper.toResponse(
                savedApplication
        );
    }

    public void delete(Long id) {

        Application application =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new ApplicationNotFoundException(id)
                        );

        /*
         * Por ahora no eliminamos físicamente.
         * Las aplicaciones pueden estar relacionadas
         * con usuarios mediante user_application_roles.
         *
         * Deshabilitamos la aplicación.
         */
        Application disabledApplication =
                new Application(
                        application.id(),
                        application.name(),
                        application.code(),
                        application.description(),
                        false,
                        application.createdAt()
                );

        applicationRepository.save(
                disabledApplication
        );
    }

    private void validateCodeNotExists(
            String code
    ) {

        if (applicationRepository.existsByCode(code)) {

            throw new ApplicationCodeAlreadyExistsException(
                    code
            );
        }
    }
}