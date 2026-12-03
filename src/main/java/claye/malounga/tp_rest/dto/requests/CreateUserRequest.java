package claye.malounga.tp_rest.dto.requests;

import claye.malounga.tp_rest.enums.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Informations nécessaires à la création administrative d'un utilisateur")
public class CreateUserRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100)
    @Schema(
            description = "Nom complet de l'utilisateur",
            example = "Claye Malounga",
            minLength = 2,
            maxLength = 100,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Size(max = 254)
    @Schema(
            description = "Adresse email unique",
            example = "user@example.com",
            format = "email",
            maxLength = 254,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @NotNull(message = "Le mot de passe est obligatoire")
    @Schema(
            description = "Mot de passe du compte (8 à 72 caractères Unicode)",
            example = "Password123",
            minLength = 8,
            maxLength = 72,
            writeOnly = true,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String password;

    @NotNull(message = "Le rôle est obligatoire")
    @Schema(
            description = "Rôle attribué au nouvel utilisateur",
            example = "USER",
            allowableValues = {"USER", "ADMIN"},
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Role role;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public void setEmail(String email) {
        this.email = email == null ? null :
                email.trim().toLowerCase(Locale.ROOT);
    }
}