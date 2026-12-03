package claye.malounga.tp_rest.controller;

import claye.malounga.tp_rest.dto.requests.CreateUserRequest;
import claye.malounga.tp_rest.dto.requests.UpdateUserRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;
import claye.malounga.tp_rest.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(
        name = "Gestion des utilisateurs",
        description = "Opérations CRUD sur les comptes utilisateurs, réservées à ADMIN"
)
public class UserController {

    private final UserService userService;

    // CREER UN UTILISATEUR
    @Operation(
            summary = "Créer un utilisateur",
            description = "Permet à un ADMIN de créer un compte USER ou ADMIN."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Utilisateur créé avec succès",
                    content = @Content(
                            schema = @Schema(implementation = UserResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Données invalides ou rôle inconnu"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "409", description = "Adresse email déjà utilisée")
    })
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Informations nécessaires à la création du compte",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateUserRequest.class),
                            examples = @ExampleObject(
                                    name = "Création utilisateur",
                                    value = """
                                            {
                                              "name": "Utilisateur Test",
                                              "email": "user@example.com",
                                              "password": "Password123",
                                              "role": "USER"
                                            }
                                            """
                            )
                    )
            )

            @Valid @RequestBody CreateUserRequest request) {

        UserResponse response = userService.createUser(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // LISTER LES UTILISATEURS
    @Operation(
            summary = "Lister les utilisateurs",
            description = "Retourne la liste de tous les utilisateurs enregistrés. ADMIN uniquement."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Liste des utilisateurs récupérée",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = UserResponse.class)
                            )
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN")
    })
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    // CONSULTER UN UTILISATEUR
    @Operation(
            summary = "Consulter un utilisateur",
            description = "Recherche un utilisateur à partir de son identifiant. ADMIN uniquement."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Utilisateur trouvé",
                    content = @Content(
                            schema = @Schema(implementation = UserResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(

            @Parameter(
                    name = "id",
                    description = "Identifiant de l'utilisateur",
                    example = "1",
                    required = true
            )
            @PathVariable Long id) {

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    // MODIFIER UN UTILISATEUR
    @Operation(
            summary = "Modifier un utilisateur",
            description = "Permet à un ADMIN de modifier un compte existant. " +
                    "Le mot de passe est facultatif : s'il est absent, " +
                    "le hash existant est conservé."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Utilisateur modifié avec succès",
                    content = @Content(
                            schema = @Schema(implementation = UserResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Données invalides ou rôle inconnu"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable"),
            @ApiResponse(responseCode = "409", description = "Adresse email déjà utilisée")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(
                    description = "Identifiant de l'utilisateur",
                    example = "1",
                    required = true,
                    name = "id"
            )
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations du compte. Le champ password est facultatif.",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UpdateUserRequest.class),
                            examples = @ExampleObject(
                                    name = "Modification utilisateur sans changement de mot de passe",
                                    value = """
                                            {
                                              "name": "Utilisateur Modifié",
                                              "email": "user@example.com",
                                              "role": "USER"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody UpdateUserRequest request) {

        UserResponse response = userService.updateUser(
                id, request
        );

        return ResponseEntity.ok(response);
    }

    // SUPPRIMER UN UTILISATEUR
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Supprimer un utilisateur",
            description = "Permet à un ADMIN de supprimer un compte utilisateur."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Utilisateur supprimé avec succès"),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(
                    description = "Identifiant de l'utilisateur",
                    example = "1",
                    required = true,
                    name = "id"
            )

            @PathVariable Long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}