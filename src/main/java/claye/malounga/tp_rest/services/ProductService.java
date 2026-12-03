package claye.malounga.tp_rest.services;

import claye.malounga.tp_rest.dto.requests.ProductRequest;
import claye.malounga.tp_rest.dto.responses.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
