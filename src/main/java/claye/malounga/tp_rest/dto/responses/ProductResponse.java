package claye.malounga.tp_rest.dto.responses;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Informations d'un produit")
public record ProductResponse(

        @Schema(description = "Identifiant unique du produit", example = "1")
        Long id,

        @Schema(description = "Nom du produit", example = "Clavier mécanique")
        String name,

        @Schema(description = "Description du produit", example = "Clavier sans fil RGB")
        String description,

        @Schema(description = "Prix du produit", example = "25000.00")
        BigDecimal price

) {
}