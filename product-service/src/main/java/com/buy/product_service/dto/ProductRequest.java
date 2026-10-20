package com.buy.product_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductRequest(
    @NotBlank @Size(min = 3, max = 60) String name,
    @Size(max = 900) String description,
    @DecimalMax("10.0") @DecimalMin("0.0") double price,
    @Min(0) int quantity,
    @NotBlank String userId
) {} 