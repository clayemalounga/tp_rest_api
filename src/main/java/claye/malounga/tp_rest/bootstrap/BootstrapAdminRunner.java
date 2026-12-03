
package claye.malounga.tp_rest.bootstrap;

import claye.malounga.tp_rest.dto.requests.CreateUserRequest;
import claye.malounga.tp_rest.enums.Role;
import claye.malounga.tp_rest.exception.EmailAlreadyExistsException;
import claye.malounga.tp_rest.repository.UserRepository;
import claye.malounga.tp_rest.services.UserService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("bootstrap")
@Slf4j
public class BootstrapAdminRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public BootstrapAdminRunner(
            UserRepository userRepository,
            UserService userService,
            @Value("${BOOTSTRAP_ADMIN_NAME:}") String adminName,
            @Value("${BOOTSTRAP_ADMIN_EMAIL:}") String adminEmail,
            @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {

        log.info("Vérification de l'existence du premier ADMIN...");

        // Vérifier si un ADMIN existe déjà
        if (userRepository.existsByRole(Role.ADMIN)) {

            log.info("Un ADMIN existe déjà. Initialisation ignorée.");
            return;
        }

        // Vérifier les variables temporaires
        validateBootstrapVariables();

        // Préparer la création du premier ADMIN
        CreateUserRequest request = new CreateUserRequest();

        request.setName(adminName);
        request.setEmail(adminEmail);
        request.setPassword(adminPassword);
        request.setRole(Role.ADMIN);

        try {

            // Réutilisation de notre service métier
            userService.createUser(request);

            log.info("Le premier compte ADMIN a été créé avec succès.");
            log.info("Arrêtez l'application et désactivez le profil bootstrap.");

        } catch (EmailAlreadyExistsException exception) {

            throw new IllegalStateException(
                    "Impossible d'initialiser le premier ADMIN : " +
                            "l'adresse email choisie est déjà utilisée. " +
                            "Aucun compte existant n'a été modifié.",
                    exception
            );
        }
    }

    private void validateBootstrapVariables() {

        if (adminName == null || adminName.isBlank()) {
            throw new IllegalStateException(
                    "La variable BOOTSTRAP_ADMIN_NAME est obligatoire."
            );
        }

        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalStateException(
                    "La variable BOOTSTRAP_ADMIN_EMAIL est obligatoire."
            );
        }

        // Ne pas supprimer les espaces du mot de passe.
        if (adminPassword == null || adminPassword.isEmpty()) {
            throw new IllegalStateException(
                    "La variable BOOTSTRAP_ADMIN_PASSWORD est obligatoire."
            );
        }
    }
}
