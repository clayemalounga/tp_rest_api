package claye.malounga.tp_rest.controller;

import claye.malounga.tp_rest.dto.requests.LoginRequest;
import claye.malounga.tp_rest.dto.requests.RegisterRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;
import claye.malounga.tp_rest.services.RegisterService;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(
        name = "Authentification",
        description = "Inscription publique des utilisateurs"
)
public class RegisterController {

    private final RegisterService registerService;

    // INSCRIPTION PUBLIQUE
    @Operation(
            summary = "Inscrire un nouvel utilisateur",
            description = "Permet à un visiteur de créer un compte. " +
                    "Le rôle USER est automatiquement attribué par le serveur.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Utilisateur créé avec succès",
                    content = @Content(
                            schema = @Schema(implementation = UserResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Données invalides ou rôle fourni"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Adresse email déjà utilisée"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Une erreur interne est survenue"
            ),
    })

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Informations nécessaires pour la tentative d'authentification",
                    content = @Content(
                            schema = @Schema(implementation = RegisterRequest.class),
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Inscription utilisateur",
                                    value = """
                                            {
                                              "name":"Claye Malounga",
                                              "email": "claye@example.com",
                                              "password": "Password123"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response = registerService.register(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }
}