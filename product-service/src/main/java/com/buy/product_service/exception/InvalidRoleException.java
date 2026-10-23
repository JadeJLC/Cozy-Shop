package com.buy.product_service.exception;

public class InvalidRoleException extends RuntimeException {

    public InvalidRoleException() {
        super("Seul un compte vendeur peut effectuer cette action.");
    }
}
