package com.buy.product_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
    @NotBlank @Size(min = 3, max = 60) String name,
    @Size(max = 900) String description,
    @DecimalMin("0.0") Double price,
    @Min(0) Integer quantity
) {}
