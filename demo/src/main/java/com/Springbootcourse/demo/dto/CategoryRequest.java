package com.Springbootcourse.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
   @NotBlank  String name
) {
    
}
