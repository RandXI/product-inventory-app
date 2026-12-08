package com.Springbootcourse.demo.service;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.Springbootcourse.demo.dto.ProductRequest;
import com.Springbootcourse.demo.dto.ProductResponse;
import com.Springbootcourse.demo.entity.Category;
import com.Springbootcourse.demo.entity.Product;
import com.Springbootcourse.demo.exception.CategoryNotFoundException;
import com.Springbootcourse.demo.exception.ProductNotFoundException;
import com.Springbootcourse.demo.repository.ProductRepository;
import com.Springbootcourse.demo.repository.CategoryRepository;
@Service 
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::mapToResponse);
    }
    private Product findProductEntityById(Long id) {
    return productRepository.findById(id)
        .orElseThrow(() -> new ProductNotFoundException("ID: " + id));
}
    public ProductResponse getProductById(Long id) {
        Product product = findProductEntityById(id);
        return mapToResponse(product);
    }
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = mapToEntity(productRequest);
        return mapToResponse(productRepository.save(product));
    }
    public ProductResponse updateProduct(Long id, ProductRequest updatedProductRequest) {
        Product existingProduct = findProductEntityById(id);
        Product updatedProduct = mapToEntity(updatedProductRequest);
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setCategory(updatedProduct.getParentCategory());
        return mapToResponse(productRepository.save(existingProduct));
    }
    public void deleteProduct(Long id) {
        Product existingProduct = findProductEntityById(id);
        productRepository.delete(existingProduct);
    }
    private Product mapToEntity(ProductRequest productRequest) {
    Product product = new Product();

    product.setName(productRequest.name());
    product.setDescription(productRequest.description());
    product.setPrice(productRequest.price());
    product.setStock(productRequest.stock());

    Category category = categoryRepository.findById(productRequest.categoryId())
       .orElseThrow(() -> new CategoryNotFoundException(
    String.valueOf(productRequest.categoryId())
));

    product.setCategory(category);

    return product;
}
    private ProductResponse mapToResponse(Product product) {
    return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getPrice(),
        product.getStock(),
        product.getDescription(),
        product.getParentCategory() != null ? product.getParentCategory().getId() : null,
        product.getParentCategory() != null ? product.getParentCategory().getName() : null
    );
}
public List<ProductResponse> getProductsByCategory(Long categoryId) {
    return productRepository.findByCategoryId(categoryId)
        .stream()
        .map(this::mapToResponse)
        .toList();
}
public List<ProductResponse> getProductsByPriceRange(
        BigDecimal minPrice,
        BigDecimal maxPrice) {
              if (minPrice.compareTo(maxPrice) > 0) {
    throw new IllegalArgumentException(
        "Minimum price cannot be greater than maximum price"
    );
}

    return productRepository
        .findByPriceGreaterThanEqualAndPriceLessThanEqual(minPrice, maxPrice)
        .stream()
        .map(this::mapToResponse)
        .toList();
}
public List<ProductResponse> searchProducts(String keyword) {
    return productRepository.findByNameContainingIgnoreCase(keyword)
        .stream()
        .map(this::mapToResponse)
        .toList();
}
public List<ProductResponse> searchProducts(String keyword, BigDecimal minPrice, BigDecimal maxPrice) {
    if (minPrice.compareTo(maxPrice) > 0) {
        throw new IllegalArgumentException(
            "Minimum price cannot be greater than maximum price"
        );
    }

    return productRepository
        .findByNameContainingIgnoreCaseAndPriceGreaterThanEqualAndPriceLessThanEqual(
            keyword,
            minPrice,
            maxPrice
        )
        .stream()
        .map(this::mapToResponse)
        .toList();
    }
}
