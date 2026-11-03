package com.buy.product_service.dto;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;

public record ErrorResponse(
    @NotBlank int status,
    @NotBlank  String message, 
    Map<String, String> errors
) {}
