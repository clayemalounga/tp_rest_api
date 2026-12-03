package claye.malounga.tp_rest.services.impl;

import claye.malounga.tp_rest.dto.requests.ProductRequest;
import claye.malounga.tp_rest.dto.responses.ProductResponse;
import claye.malounga.tp_rest.entity.Product;
import claye.malounga.tp_rest.exception.BadRequestException;
import claye.malounga.tp_rest.exception.NotFoundException;
import claye.malounga.tp_rest.repository.ProductRepository;
import claye.malounga.tp_rest.services.ProductService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    // CREATION D'UN PRODUIT
    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        String name = normalizeName(request.getName());

        validateDescription(request.getDescription());
        validatePrice(request.getPrice());

        Product product = new Product();

        product.setName(name);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    // LISTER LES PRODUITS
    @Override
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // CONSULTER UN PRODUIT
    @Override
    public ProductResponse getProductById(Long id) {

        Product product = findProductById(id);

        return mapToResponse(product);
    }

    // MODIFIER UN PRODUIT
    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = findProductById(id);

        String name = normalizeName(request.getName());

        validateDescription(request.getDescription());
        validatePrice(request.getPrice());

        product.setName(name);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    // SUPPRIMER UN PRODUIT
    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProductById(id);

        productRepository.delete(product);
    }

    // RECHERCHER UN PRODUIT PAR SON ID
    private Product findProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Produit introuvable avec l'identifiant : " + id
                ));
    }

    // NORMALISER LE NOM
    private String normalizeName(String name) {

        if (name == null) {
            throw new BadRequestException(
                    "Le nom du produit est obligatoire"
            );
        }

        String normalized = name.strip();

        int length = normalized.codePointCount(
                0, normalized.length()
        );

        if (length < 2 || length > 100) {
            throw new BadRequestException(
                    "Le nom du produit doit contenir entre 2 et 100 caractères"
            );
        }

        return normalized;
    }

    // VALIDER LA DESCRIPTION
    private void validateDescription(String description) {

        if (description != null) {

            int length = description.codePointCount(
                    0, description.length()
            );

            if (length > 1000) {
                throw new BadRequestException(
                        "La description ne doit pas dépasser 1000 caractères"
                );
            }
        }
    }

    // VALIDER LE PRIX
    private void validatePrice(BigDecimal price) {

        if (price == null) {
            throw new BadRequestException(
                    "Le prix est obligatoire"
            );
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Le prix doit être strictement positif"
            );
        }

        // Refuser les valeurs avec plus de deux décimales,
        // même lorsque les décimales supplémentaires sont des zéros.
        if (price.scale() > 2) {
            throw new BadRequestException(
                    "Le prix ne doit pas dépasser deux chiffres après la virgule"
            );
        }
    }

    // CONVERSION PRODUCT VERS PRODUCTRESPONSE
    private ProductResponse mapToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }
}