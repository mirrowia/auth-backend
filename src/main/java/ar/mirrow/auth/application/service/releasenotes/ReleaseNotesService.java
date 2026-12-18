package ar.mirrow.auth.application.service.releasenotes;

import ar.mirrow.auth.application.dto.releasenotes.ReleaseSeenResponse;
import ar.mirrow.auth.application.exception.application.ApplicationNotFoundException;
import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import ar.mirrow.auth.domain.model.UserReleaseSeen;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.domain.repository.UserReleaseSeenRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Novedades: guarda hasta qué versión vio cada usuario las notas
 * de versión de cada aplicación. Las notas en sí se publican con
 * cada frontend (release-notes.json).
 */
@Service
@RequiredArgsConstructor
public class ReleaseNotesService {

    private final UserRepository userRepository;

    private final UserApplicationRoleRepository userApplicationRoleRepository;

    private final UserReleaseSeenRepository userReleaseSeenRepository;

    public List<ReleaseSeenResponse> findSeen(
            String username
    ) {

        User user = findUser(username);

        return userReleaseSeenRepository
                .findAllByUserId(user.id())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ReleaseSeenResponse markSeen(
            String username,
            String applicationCode,
            String version
    ) {

        User user = findUser(username);

        // Solo se registran aplicaciones a las que el usuario tiene acceso
        UserApplicationRoleDetail access =
                userApplicationRoleRepository
                        .findDetailsByUserId(user.id())
                        .stream()
                        .filter(detail ->
                                detail.applicationCode()
                                        .equalsIgnoreCase(applicationCode)
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new ApplicationNotFoundException(applicationCode)
                        );

        UserReleaseSeen saved =
                userReleaseSeenRepository.save(
                        new UserReleaseSeen(
                                null,
                                user.id(),
                                access.applicationId(),
                                access.applicationCode(),
                                version,
                                LocalDateTime.now()
                        )
                );

        return toResponse(saved);
    }

    private User findUser(
            String username
    ) {

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"
                        )
                );
    }

    private ReleaseSeenResponse toResponse(
            UserReleaseSeen seen
    ) {

        return new ReleaseSeenResponse(
                seen.applicationCode(),
                seen.lastSeenVersion(),
                seen.seenAt()
        );
    }
}
