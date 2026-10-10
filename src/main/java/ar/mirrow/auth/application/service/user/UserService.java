package ar.mirrow.auth.application.service.user;

import ar.mirrow.auth.application.dto.user.UserCreateRequest;
import ar.mirrow.auth.application.dto.user.UserResponse;
import ar.mirrow.auth.application.dto.user.UserUpdateRequest;
import ar.mirrow.auth.application.exception.user.EmailAlreadyExistsException;
import ar.mirrow.auth.application.exception.user.UserNotFoundException;
import ar.mirrow.auth.application.exception.user.UsernameAlreadyExistsException;
import ar.mirrow.auth.application.mapper.dto.UserDtoMapper;
import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponse create(UserCreateRequest request) {

        String username = normalizeUsername(request.username());
        String email = normalizeEmail(request.email());
        String name = normalizePersonName(request.name());
        String lastName = normalizePersonName(request.lastName());

        validateUsernameNotExists(request.username());
        validateEmailNotExists(request.email());

        String encodedPassword =
                passwordEncoder.encode(request.password());

        LocalDateTime now =
                LocalDateTime.now();

        User user = new User(
                null,
                name,
                lastName,
                email,
                username,
                encodedPassword,
                true,
                null,
                now,
                now
        );

        User savedUser =
                userRepository.save(user);

        return userDtoMapper.toResponse(savedUser);
    }

    public List<UserResponse> findAll() {

        return userRepository.findAll()
                .stream()
                .map(userDtoMapper::toResponse)
                .toList();
    }

    public UserResponse findById(Long id) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new UserNotFoundException(id)
                        );

        return userDtoMapper.toResponse(user);
    }

    public UserResponse update(
            Long id,
            UserUpdateRequest request
    ) {

        User existingUser =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new UserNotFoundException(id)
                        );

        // Normalizar los datos recibidos.
        String username = request.username() != null
                ? normalizeUsername(request.username())
                : existingUser.username();

        String email = request.email() != null
                ? normalizeEmail(request.email())
                : existingUser.email();

        String name = request.name() != null
                ? normalizePersonName(request.name())
                : existingUser.name();

        String lastName = request.lastName() != null
                ? normalizePersonName(request.lastName())
                : existingUser.lastName();

        // Validar duplicados utilizando los valores normalizados.
        if (!username.equals(existingUser.username())) {
            validateUsernameNotExists(username);
        }

        if (!email.equals(existingUser.email())) {
            validateEmailNotExists(email);
        }

        // Conservar la contraseña actual, salvo que se envíe una nueva.
        String password = existingUser.password();

        if (request.password() != null
                && !request.password().isBlank()) {

            password = passwordEncoder.encode(
                    request.password()
            );
        }

        // Construir el usuario actualizado.
        User updatedUser = new User(
                existingUser.id(),
                name,
                lastName,
                email,
                username,
                password,
                request.enabled() != null
                        ? request.enabled()
                        : existingUser.enabled(),
                existingUser.lastLogin(),
                existingUser.createdAt(),
                LocalDateTime.now()
        );

        User savedUser = userRepository.save(updatedUser);

        return userDtoMapper.toResponse(savedUser);
    }

    public void delete(Long id) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new UserNotFoundException(id)
                        );

        userRepository.delete(user);
    }

    private String normalizeUsername(String username) {
        return username == null
                ? null
                : username.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeEmail(String email) {
        return email == null
                ? null
                : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePersonName(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.forLanguageTag("es-AR"));

        StringBuilder result = new StringBuilder(normalized.length());
        boolean capitalizeNext = true;

        for (int i = 0; i < normalized.length();) {
            int character = normalized.codePointAt(i);

            result.appendCodePoint(
                    capitalizeNext
                            ? Character.toUpperCase(character)
                            : character
            );

            capitalizeNext = Character.isWhitespace(character)
                    || character == '-'
                    || character == '\''
                    || character == '’';

            i += Character.charCount(character);
        }

        return result.toString();
    }

    private void validateUsernameNotExists(
            String username
    ) {

        if (userRepository.existsByUsername(username)) {

            throw new UsernameAlreadyExistsException(
                    username
            );
        }
    }

    private void validateEmailNotExists(
            String email
    ) {

        if (userRepository.existsByEmail(email)) {

            throw new EmailAlreadyExistsException(
                    email
            );
        }
    }
}