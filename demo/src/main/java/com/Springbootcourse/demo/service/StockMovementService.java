package com.Springbootcourse.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.Springbootcourse.demo.dto.StockMovementRequest;
import com.Springbootcourse.demo.dto.StockMovementResponse;
import com.Springbootcourse.demo.entity.StockMovement;
import com.Springbootcourse.demo.exception.ProductNotFoundException;
import com.Springbootcourse.demo.exception.StockAmountExceededException;
import com.Springbootcourse.demo.repository.ProductRepository;
import com.Springbootcourse.demo.repository.StockMovementRepository;
import org.springframework.transaction.annotation.Transactional;
import com.Springbootcourse.demo.enumtypes.StockMovementType;

@Service 
public class StockMovementService {
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;

    public StockMovementService(StockMovementRepository stockMovementRepository, ProductRepository productRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public void stockOut(Long productId,StockMovementRequest request){
        var product = productRepository.findWithLockingById(productId).orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));
        if(product.getStock() < request.quantity()){
            throw new StockAmountExceededException("Insufficient stock for product ID: " + productId);
        }
        product.setStock(product.getStock() - request.quantity());
        StockMovement stockMovement = new StockMovement();
        stockMovement.setProduct(product);
        stockMovement.setQuantity(request.quantity());
        stockMovement.setReason(request.reason());
        stockMovement.setMovementType(StockMovementType.OUT);
        stockMovementRepository.save(stockMovement);
    }
    @Transactional
    public void stockIn(Long productId,StockMovementRequest request){
        var product = productRepository.findWithLockingById(productId).orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));
        product.setStock(product.getStock() + request.quantity());
        StockMovement stockMovement = new StockMovement();
        stockMovement.setProduct(product);
        stockMovement.setQuantity(request.quantity());
        stockMovement.setReason(request.reason());
        stockMovement.setMovementType(StockMovementType.IN);
        stockMovementRepository.save(stockMovement);
    }
    @Transactional(readOnly = true)
    public Page<StockMovementResponse> getStockMovementsByProductId(Long productId, Pageable pageable) {
        productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));
        var response = stockMovementRepository.findByProductId(productId, pageable).map(
            stockMovement -> new StockMovementResponse(
                stockMovement.getId(),
                stockMovement.getProduct().getId(),
                stockMovement.getProduct().getName(),
                stockMovement.getQuantity(),
                stockMovement.getMovementType(),
                stockMovement.getCreatedAt()
            )
        );
        return response;
    }
}
