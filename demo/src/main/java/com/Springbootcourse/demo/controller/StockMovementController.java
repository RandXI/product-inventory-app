package com.Springbootcourse.demo.controller;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.Springbootcourse.demo.dto.StockMovementRequest;
import com.Springbootcourse.demo.dto.StockMovementResponse;
import com.Springbootcourse.demo.service.StockMovementService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;


import org.springframework.web.bind.annotation.*;

@RestController 
public class StockMovementController {
    private final StockMovementService stockMovementService;
    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping("/products/{productId}/stock-out")
    public void stockOut(@PathVariable Long productId,@Valid  @RequestBody StockMovementRequest request) {
        stockMovementService.stockOut(productId, request);
    }
    @PostMapping ("/products/{productId}/stock-in")
    public void stockIn(@PathVariable Long productId,@Valid  @RequestBody StockMovementRequest request) {
        stockMovementService.stockIn(productId, request);
    }
    
    @GetMapping ("/products/{productId}/stock-movements")
    public Page<StockMovementResponse> getStockMovementsByProductId(@PathVariable Long productId, Pageable pageable) {
        return stockMovementService.getStockMovementsByProductId(productId, pageable);
    }
}
