package com.buy.media_service.dto;

public record ImageResponse(
    String extension,
    byte[] rawData
) {
    
}
