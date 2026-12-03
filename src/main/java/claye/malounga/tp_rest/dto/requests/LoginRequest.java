
package claye.malounga.tp_rest.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Informations d'authentification")
public class LoginRequest {

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Schema(
            description = "Adresse email du compte",
            example = "claye@example.com",
            format = "email",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Schema(
            description = "Mot de passe du compte",
            example = "Password123",
            writeOnly = true,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String password;

    public void setEmail(String email) {
        this.email = email == null ? null :
                email.trim().toLowerCase(Locale.ROOT);
    }
}

