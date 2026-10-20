package com.buy.product_service.exception;

public class ProductIsNotYoursException extends RuntimeException {

    public ProductIsNotYoursException() {
        super("Vous ne pouvez pas modifier un produit que ne vous appartient pas.");
    }

}