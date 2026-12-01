package com.buy.media_service.exception;

public class TooManyImagesException extends RuntimeException {
    public TooManyImagesException(long maxImages) {
        super("Trop d'images sont associées à ce produit. Supprimez-en avant d'en ajouter une autre. Maximum : " + maxImages);
    }
}