package com.buy.user_service.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException() {
        super("Erreur 404 [Not Found] : Impossible de trouver cet utilisateur. Vérifiez les informations et réessayez.");
    }

    public UserNotFoundException(String msg) {
        super("Erreur 404 [Not Found] : Impossible de trouver cet utilisateur. Vérifiez les informations et réessayez : " + msg);
    }
}
