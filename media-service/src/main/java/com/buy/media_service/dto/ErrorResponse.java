package com.buy.media_service.dto;

import java.util.Map;

public record ErrorResponse(
    int status,
    String message, 
    Map<String, String> errors
) {}
