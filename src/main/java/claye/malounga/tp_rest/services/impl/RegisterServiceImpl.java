package claye.malounga.tp_rest.services.impl;

import claye.malounga.tp_rest.dto.requests.RegisterRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;
import claye.malounga.tp_rest.entity.User;
import claye.malounga.tp_rest.enums.Role;
import claye.malounga.tp_rest.exception.BadRequestException;
import claye.malounga.tp_rest.exception.EmailAlreadyExistsException;
import claye.malounga.tp_rest.exception.EmailConstraintHandler;
import claye.malounga.tp_rest.repository.UserRepository;
import claye.malounga.tp_rest.services.RegisterService;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailConstraintHandler emailConstraintHandler;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {

        String name = normalizeName(request.getName());
        String email = normalizeEmail(request.getEmail());

        validatePassword(request.getPassword());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                    "Cette adresse email est déjà utilisée"
            );
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Le rôle est toujours attribué par le serveur.
        user.setRole(Role.USER);

        try {
            User savedUser = userRepository.saveAndFlush(user);

            return mapToResponse(savedUser);

        } catch (DataIntegrityViolationException exception) {

            if (emailConstraintHandler.isEmailConstraintViolation(exception)) {
                throw new EmailAlreadyExistsException(
                        "Cette adresse email est déjà utilisée"
                );
            }

            throw exception;
        }
    }

    private String normalizeName(String name) {

        if (name == null) {
            throw new BadRequestException(
                    "Le nom est obligatoire"
            );
        }

        String normalized = name.strip();

        int length = normalized.codePointCount(
                0, normalized.length()
        );

        if (length < 2 || length > 100) {
            throw new BadRequestException(
                    "Le nom doit contenir entre 2 et 100 caractères"
            );
        }

        return normalized;
    }

    private String normalizeEmail(String email) {

        if (email == null) {
            throw new BadRequestException(
                    "L'email est obligatoire"
            );
        }

        String normalized = email.strip()
                .toLowerCase(Locale.ROOT);

        if (normalized.isEmpty() || normalized.length() > 254) {
            throw new BadRequestException(
                    "L'adresse email est invalide"
            );
        }

        return normalized;
    }

    private void validatePassword(String password) {

        if (password == null) {
            throw new BadRequestException(
                    "Le mot de passe est obligatoire"
            );
        }

        int length = password.codePointCount(
                0, password.length()
        );

        if (length < 8 || length > 72) {
            throw new BadRequestException(
                    "Le mot de passe doit contenir entre 8 et 72 caractères"
            );
        }
    }

    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}