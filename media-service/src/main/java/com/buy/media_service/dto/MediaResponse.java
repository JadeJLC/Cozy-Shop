package com.buy.media_service.dto;

import com.buy.media_service.model.Media;

public record MediaResponse( 
    String id,
    String productId,
    String fileName
) {

    public static MediaResponse from(Media media) {
        return new MediaResponse(
        media.getId(),
        media.getProductId(),
        media.getFileName()
    );
    }
} 