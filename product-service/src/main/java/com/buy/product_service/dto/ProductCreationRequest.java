package com.buy.product_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductCreationRequest(
    @NotBlank @Size(min = 3, max = 60) String name,
    @Size(max = 900) String description,
    @DecimalMin("1.0") Double price,
    @Min(1) Integer quantity
) {
    
}
