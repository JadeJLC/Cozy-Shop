package com.buy.product_service.exception;

public class ProductAlreadyExistsException extends RuntimeException {

    public ProductAlreadyExistsException() {
        super("Un produit avec le même nom et la même description est déjà disponible dans votre boutique. Supprimez ou mettez à jour le produit existant avant de réessayer.");
    }

    public ProductAlreadyExistsException(String msg) {
        super("Un produit avec le même nom et la même description est déjà disponible dans votre boutique. Supprimez ou mettez à jour le produit existant avant de réessayer : " + msg);
    }

    
}
