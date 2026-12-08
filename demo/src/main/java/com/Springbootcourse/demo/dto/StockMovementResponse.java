package com.Springbootcourse.demo.dto;

import java.time.LocalDateTime;
import com.Springbootcourse.demo.enumtypes.StockMovementType;

public record StockMovementResponse(
    Long id,
    Long productId,
    String productName,
    Integer quantity,
    StockMovementType movementType,
    LocalDateTime createdAt
) {}