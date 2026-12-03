package claye.malounga.tp_rest.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Informations nécessaires à la création ou à la modification d'un produit")
public class ProductRequest {

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Size(min = 2, max = 100)
    @Schema(
            description = "Nom du produit",
            example = "Clavier mécanique",
            minLength = 2,
            maxLength = 100,
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @Size(max = 1000)
    @Schema(
            description = "Description du produit (facultative)",
            example = "Clavier mécanique sans fil RGB",
            maxLength = 1000,
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false)
    @Schema(
            description = "Prix strictement positif, avec au maximum deux décimales",
            example = "25000.00",
            minimum = "0.01",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private BigDecimal price;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }
}