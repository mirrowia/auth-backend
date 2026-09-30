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

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponse create(UserCreateRequest request) {

        validateUsernameNotExists(request.username());
        validateEmailNotExists(request.email());

        String encodedPassword =
                passwordEncoder.encode(request.password());

        LocalDateTime now =
                LocalDateTime.now();

        User user = new User(
                null,
                request.name(),
                request.lastName(),
                request.email(),
                request.username(),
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

        if (request.username() != null
                && !request.username()
                .equals(existingUser.username())) {

            validateUsernameNotExists(
                    request.username()
            );
        }

        if (request.email() != null
                && !request.email()
                .equals(existingUser.email())) {

            validateEmailNotExists(
                    request.email()
            );
        }

        String password =
                existingUser.password();

        if (request.password() != null
                && !request.password().isBlank()) {

            password =
                    passwordEncoder.encode(
                            request.password()
                    );
        }

        User updatedUser = new User(
                existingUser.id(),

                request.name() != null
                        ? request.name()
                        : existingUser.name(),

                request.lastName() != null
                        ? request.lastName()
                        : existingUser.lastName(),

                request.email() != null
                        ? request.email()
                        : existingUser.email(),

                request.username() != null
                        ? request.username()
                        : existingUser.username(),

                password,

                request.enabled() != null
                        ? request.enabled()
                        : existingUser.enabled(),

                existingUser.lastLogin(),

                existingUser.createdAt(),

                LocalDateTime.now()
        );

        User savedUser =
                userRepository.save(updatedUser);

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