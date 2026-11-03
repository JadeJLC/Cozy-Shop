package com.buy.product_service.exception;

public class ProductIsNotYoursException extends RuntimeException {

    public ProductIsNotYoursException() {
        super("Vous ne pouvez pas modifier ou supprimer un produit qui ne vous appartient pas.");
    }

}