    package com.Springbootcourse.demo.controller;

    import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.http.*;
    import jakarta.validation.*;

    import com.Springbootcourse.demo.service.ProductService;
    import com.Springbootcourse.demo.dto.ProductRequest;
    import com.Springbootcourse.demo.dto.ProductResponse;

    @RestController
    public class ProductController {
        private final ProductService productService;
        public ProductController(ProductService productService) {
            this.productService = productService;
        }
        @GetMapping("/products")
        public Page<ProductResponse> getAllProducts(Pageable pageable) {
            return productService.getAllProducts(pageable);
        }
        @GetMapping ("/products/{id}")
        public ProductResponse getProductById(@PathVariable Long id) {
            return productService.getProductById(id);
        }
        @PostMapping("/products")
        public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest) {
            ProductResponse createdProduct = productService.createProduct(productRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        }
        @PutMapping("/products/{id}")
        public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest updatedProductRequest) {
            ProductResponse updatedProduct = productService.updateProduct(id, updatedProductRequest);
            return ResponseEntity.status(HttpStatus.OK).body(updatedProduct);
        }
        @DeleteMapping("/products/{id}")
        public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
            productService.deleteProduct(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        @GetMapping("/products/category/{categoryId}")
public ResponseEntity<List<ProductResponse>> getProductsByCategory(
        @PathVariable Long categoryId) {
    return ResponseEntity.ok(
        productService.getProductsByCategory(categoryId)
    );
}
@GetMapping("/products/price-range")
public ResponseEntity<List<ProductResponse>> getProductsByPriceRange(
        @RequestParam BigDecimal minPrice,
        @RequestParam BigDecimal maxPrice) {

    return ResponseEntity.ok(
        productService.getProductsByPriceRange(minPrice, maxPrice)
    );
}
@GetMapping("/products/search")
public ResponseEntity<List<ProductResponse>> searchProducts(
        @RequestParam String keyword) {

    return ResponseEntity.ok(
        productService.searchProducts(keyword)
    );
}
@GetMapping ("/products/search/filters")
public ResponseEntity<List<ProductResponse>> searchProducts(
        @RequestParam String keyword,
        @RequestParam BigDecimal minPrice,
        @RequestParam BigDecimal maxPrice) {

    return ResponseEntity.ok(
        productService.searchProducts(keyword, minPrice, maxPrice)
    );
    }
}