package com.Springbootcourse.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockMovementRequest(@NotNull @Positive  Integer quantity,String reason) {
    
}
