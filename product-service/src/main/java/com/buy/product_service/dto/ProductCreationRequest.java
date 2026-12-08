package com.buy.product_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductCreationRequest(
    @NotBlank @Size(min = 3, max = 60) String name,
    @Size(max = 900) String description,
    @NotNull @DecimalMin("0.1") @DecimalMax("8000") Double price,
    @NotNull @Min(1) Integer quantity
) {
    
}
