package com.buy.product_service.exception;

public class InvalidRoleException extends RuntimeException {

    public InvalidRoleException() {
        super("Seul un compte vendeur peut effectuer cette action. Vous pouvez changer de type de compte dans votre profil pour commencer à vendre des produits.");
    }
}
