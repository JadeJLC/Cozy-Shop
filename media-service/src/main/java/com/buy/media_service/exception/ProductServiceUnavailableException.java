package com.buy.media_service.exception;

public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException() {
        super("Le service des produits est temporairement inaccessible. Veuillez réessayer plus tard.");
    }
    
}
