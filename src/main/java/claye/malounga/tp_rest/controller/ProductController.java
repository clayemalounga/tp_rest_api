package claye.malounga.tp_rest.controller;

import claye.malounga.tp_rest.dto.requests.ProductRequest;
import claye.malounga.tp_rest.dto.responses.ProductResponse;
import claye.malounga.tp_rest.services.ProductService;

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
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(
        name = "Gestion des produits",
        description = "Opérations CRUD sur les produits"
)
public class ProductController {

    private final ProductService productService;

    // CREER UN PRODUIT
    @PostMapping
    @Operation(
            summary = "Créer un produit",
            description = "Permet à un ADMIN de créer un nouveau produit."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Produit créé avec succès",
                    content = @Content(
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Données du produit invalides"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN")
    })
    public ResponseEntity<ProductResponse> createProduct(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Informations du produit à créer",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductRequest.class),
                            examples = @ExampleObject(
                                    name = "Nouveau produit",
                                    value = """
                                            {
                                              "name": "Clavier mécanique",
                                              "description": "Clavier mécanique sans fil",
                                              "price": 25000.00
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = productService.createProduct(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // LISTER LES PRODUITS
    @GetMapping
    @Operation(
            summary = "Lister les produits",
            description = "Retourne la liste des produits. Accessible à USER et ADMIN."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Liste des produits récupérée",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ProductResponse.class)
                            )
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        return ResponseEntity.ok(
                productService.getAllProducts()
        );
    }

    // CONSULTER UN PRODUIT
    @GetMapping("/{id}")
    @Operation(
            summary = "Consulter un produit",
            description = "Recherche un produit à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Produit trouvé",
                    content = @Content(
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(
                    description = "Identifiant du produit",
                    example = "1",
                    required = true
            )
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    // MODIFIER UN PRODUIT
    @Operation(
            summary = "Modifier un produit",
            description = "Permet à un ADMIN de modifier un produit existant."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Produit modifié avec succès",
                    content = @Content(
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(description = "Identifiant du produit", example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations du produit",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductRequest.class),
                            examples = @ExampleObject(
                                    name = "Modification produit",
                                    value = """
                                            {
                                              "name": "Clavier mécanique Pro",
                                              "description": "Clavier mécanique sans fil RGB",
                                              "price": 30000.00
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = productService.updateProduct(
                id, request
        );

        return ResponseEntity.ok(response);
    }

    // SUPPRIMER UN PRODUIT
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Supprimer un produit",
            description = "Permet à un ADMIN de supprimer un produit existant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé avec succès"),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès réservé à ADMIN"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(
                    description = "Identifiant du produit",
                    example = "1",
                    required = true
            )

            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}