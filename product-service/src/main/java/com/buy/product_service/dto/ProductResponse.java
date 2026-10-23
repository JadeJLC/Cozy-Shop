package com.buy.product_service.dto;

public record ProductResponse(
    String name,
    String description,
    Double price,
    Integer quantity,
    String sellerId
) {} 