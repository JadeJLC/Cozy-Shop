package com.buy.product_service.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException() {
        super("Impossible de trouver ce produit. Vérifiez les informations et réessayez.");
    }

    public ProductNotFoundException(String msg) {
        super("Impossible de trouver ce produit. Vérifiez les informations et réessayez : " + msg);
    }
}

