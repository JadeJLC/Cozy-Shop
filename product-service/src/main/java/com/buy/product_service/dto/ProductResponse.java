package com.buy.product_service.dto;

import com.buy.product_service.model.Product;

public record ProductResponse(
    String id,
    String name,
    String description,
    Double price,
    Integer quantity,
    String sellerId
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getDescription(),
        product.getPrice(),
        product.getQuantity(),
        product.getUserId()
    );

    }
} 