package com.example.exam_java.service;

import com.example.exam_java.dto.ProductRequest;
import com.example.exam_java.dto.ProductResponse;
import com.example.exam_java.entity.Product;
import com.example.exam_java.exception.ResourceNotFoundException;
import com.example.exam_java.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Service métier pour la gestion des produits.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final InputValidator validator;

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = getExistingProduct(id);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        ValidatedProductData data = validateProductRequest(request);
        Product product = Product.builder()
                .name(data.name())
                .description(data.description())
                .price(data.price())
                .build();
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getExistingProduct(id);
        ValidatedProductData data = validateProductRequest(request);

        product.setName(data.name());
        product.setDescription(data.description());
        product.setPrice(data.price());

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Product product = getExistingProduct(id);
        productRepository.delete(product);
    }

    private Product getExistingProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable"));
    }

    private ValidatedProductData validateProductRequest(ProductRequest request) {
        Map<String, String> errors = validator.newErrorsMap();
        String name = validator.validateAndNormalizeName(request.getName(), errors);
        String description = validator.validateDescription(request.getDescription(), errors);
        BigDecimal price = validator.validatePrice(request.getPrice(), errors);
        validator.throwIfErrors(errors);
        return new ValidatedProductData(name, description, price);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }

    private record ValidatedProductData(String name, String description, BigDecimal price) {
    }
}
