package claye.malounga.tp_rest.dto.responses;

import claye.malounga.tp_rest.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informations publiques d'un utilisateur")
public record UserResponse(

        @Schema(description = "Identifiant unique", example = "1")
        Long id,

        @Schema(description = "Nom complet", example = "Claye Malounga")
        String name,

        @Schema(description = "Adresse email", example = "claye@example.com")
        String email,

        @Schema(description = "Rôle de l'utilisateur", example = "USER")
        Role role
) {
}