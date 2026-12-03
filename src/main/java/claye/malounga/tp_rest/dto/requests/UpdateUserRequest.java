package claye.malounga.tp_rest.dto.requests;

import claye.malounga.tp_rest.enums.Role;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.util.Locale;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Informations pour la modification d'un utilisateur")
public class UpdateUserRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100)
    @Schema(
            description = "Nouveau nom de l'utilisateur",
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
            description = "Nouvelle adresse email",
            example = "claye@example.com",
            format = "email",
            maxLength = 254,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @NotNull(message = "Le rôle est obligatoire")
    @Schema(
            description = "Nouveau rôle de l'utilisateur",
            example = "USER",
            allowableValues = {"USER", "ADMIN"},
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Role role;

    @Schema(
            description = "Nouveau mot de passe. Facultatif. S'il est absent, le mot de passe actuel est conservé.",
            example = "NewPassword123",
            minLength = 8,
            maxLength = 72,
            writeOnly = true,
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String password;

    @Schema(hidden = true)
    @Setter(AccessLevel.NONE)
    private boolean passwordProvided;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public void setEmail(String email) {
        this.email = email == null ? null :
                email.trim().toLowerCase(Locale.ROOT);
    }

    @JsonSetter("password")
    public void setPassword(String password) {
        this.password = password;
        this.passwordProvided = true;
    }

    @JsonIgnore
    public boolean isPasswordProvided() {
        return passwordProvided;
    }
}