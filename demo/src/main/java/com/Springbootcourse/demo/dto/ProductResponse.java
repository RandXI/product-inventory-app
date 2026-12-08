package com.Springbootcourse.demo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductResponse(
    @NotNull Long id,
    @NotBlank String name,
    @NotNull BigDecimal price,
    @NotNull Integer stock,
    String description,
    Long categoryId,
    String categoryName
) {

}