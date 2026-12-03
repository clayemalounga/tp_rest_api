package claye.malounga.tp_rest.services.impl;

import claye.malounga.tp_rest.dto.requests.CreateUserRequest;
import claye.malounga.tp_rest.dto.requests.UpdateUserRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;
import claye.malounga.tp_rest.entity.User;
import claye.malounga.tp_rest.exception.BadRequestException;
import claye.malounga.tp_rest.exception.EmailAlreadyExistsException;
import claye.malounga.tp_rest.exception.EmailConstraintHandler;
import claye.malounga.tp_rest.exception.NotFoundException;
import claye.malounga.tp_rest.repository.UserRepository;
import claye.malounga.tp_rest.services.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailConstraintHandler emailConstraintHandler;

    // CREER UN UTILISATEUR PAR ADMIN
    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        String name = normalizeName(request.getName());
        String email = normalizeEmail(request.getEmail());

        validatePassword(request.getPassword());

        if (request.getRole() == null) {
            throw new BadRequestException(
                    "Le rôle est obligatoire"
            );
        }

        checkEmailAvailability(email);

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole(request.getRole());

        return saveUser(user);
    }

    // LISTER LES UTILISATEURS
    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // CONSULTER UN UTILISATEUR
    @Override
    public UserResponse getUserById(Long id) {

        User user = findUserById(id);

        return mapToResponse(user);
    }

    // MODIFIER UN UTILISATEUR
    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        User user = findUserById(id);

        // Normalisation et validation des données
        String name = normalizeName(request.getName());
        String email = normalizeEmail(request.getEmail());

        if (request.getRole() == null) {
            throw new BadRequestException(
                    "Le rôle est obligatoire"
            );
        }

        // Vérifier l'email uniquement s'il change.
        if (!user.getEmail().equals(email)) {
            checkEmailAvailability(email);
        }

        // Préparer le nouveau hash si un mot de passe est fourni.
        String newPasswordHash = null;

        if (request.isPasswordProvided()) {

            validatePassword(request.getPassword());

            newPasswordHash = passwordEncoder.encode(
                    request.getPassword()
            );
        }

        // Mise à jour de l'utilisateur
        user.setName(name);
        user.setEmail(email);
        user.setRole(request.getRole());

        // Si le password est absent, on conserve l'ancien hash.
        if (request.isPasswordProvided()) {
            user.setPasswordHash(newPasswordHash);
        }

        return saveUser(user);
    }

    // SUPPRIMER UN UTILISATEUR
    @Override
    @Transactional
    public void deleteUser(Long id) {

        User user = findUserById(id);

        userRepository.delete(user);
    }

    // RECHERCHER UN UTILISATEUR PAR SON ID
    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Utilisateur introuvable avec l'identifiant : " + id
                ));
    }

    // VERIFIER SI L'EMAIL EST DEJA UTILISE
    private void checkEmailAvailability(String email) {

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                    "Cette adresse email est déjà utilisée"
            );
        }
    }

    // SAUVEGARDER ET DETECTER LES CONFLITS D'EMAIL
    private UserResponse saveUser(User user) {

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

    // NORMALISER LE NOM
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

    // NORMALISER L'EMAIL
    private String normalizeEmail(String email) {

        if (email == null) {
            throw new BadRequestException(
                    "L'email est obligatoire"
            );
        }

        String normalized = email.strip()
                .toLowerCase(Locale.ROOT);

        int length = normalized.codePointCount(
                0, normalized.length()
        );

        if (length == 0 || length > 254) {
            throw new BadRequestException(
                    "L'adresse email est invalide"
            );
        }

        return normalized;
    }

    // VALIDER LE MOT DE PASSE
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

    // CONVERTIR USER VERS USERRESPONSE
    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}