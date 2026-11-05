package com.buy.media_service.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException() {
        super("Impossible de trouver ce produit. Vérifiez les informations et réessayez.");
    }
}

