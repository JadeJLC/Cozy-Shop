package com.buy.product_service.exception;

public class InvalidRoleException extends RuntimeException {

    public InvalidRoleException() {
        super("Seul le vendeur du produit peut effectuer cette action.");
    }

    public InvalidRoleException(String msg) {
        super("Seul le vendeur du produit peut effectuer cette action : " + msg);
    }
}
