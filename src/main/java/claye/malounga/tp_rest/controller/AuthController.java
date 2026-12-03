package claye.malounga.tp_rest.controller;

import claye.malounga.tp_rest.dto.requests.LoginRequest;
import claye.malounga.tp_rest.dto.responses.AuthResponse;
import claye.malounga.tp_rest.services.Authservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Authentification",
        description = "Gestion de l'inscription et de la connexion des utilisateurs"
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final Authservice authService;

    // CONNEXION
    @Operation(
            summary = "Authentifier un utilisateur",
            description = "Permet à un utilisateur de se connecter avec son email et son mot de passe.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentification réussie"),
            @ApiResponse(responseCode = "400", description = "Données de connexion invalides"),
            @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect"),
            @ApiResponse(responseCode = "500", description = "Une erreur interne est survenue")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Informations nécessaires pour la tentative d'authentification",
                    content = @Content(
                            schema = @Schema(implementation = LoginRequest.class),
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Inscription utilisateur",
                                    value = """
                                            {
                                              "email": "claye@example.com",
                                              "password": "Password123"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}