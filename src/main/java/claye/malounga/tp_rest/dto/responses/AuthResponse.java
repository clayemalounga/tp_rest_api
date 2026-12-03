package claye.malounga.tp_rest.dto.responses;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse retournée après une authentification réussie")
public record AuthResponse(

        @Schema(
                description = "Jeton JWT d'accès",
                example = "eyJhbGciOiJIUzI1NiJ9...",
                format = "jwt"
        )
        String accessToken,

        @Schema(description = "Type du token", example = "Bearer")
        String tokenType,

        @Schema(description = "Durée de validité du token en secondes", example = "900")
        long expiresIn

) {
}