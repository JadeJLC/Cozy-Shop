package com.buy.media_service.exception;

import org.springframework.beans.factory.annotation.Value;

public class TooManyImagesException extends RuntimeException {
    @Value ("${max-images-per-product}")
    private static long maxImages;

    public TooManyImagesException() {
        super("Trop d'images sont associées à ce produit. Supprimez-en avant d'en ajouter une autre. Maximum : " + maxImages);
    }

    
}
