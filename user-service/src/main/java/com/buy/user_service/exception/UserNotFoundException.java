package com.buy.user_service.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException() {
        super("Impossible de trouver cet utilisateur. Vérifiez les informations et réessayez.");
    }

    public UserNotFoundException(String msg) {
        super("Impossible de trouver cet utilisateur. Vérifiez les informations et réessayez : " + msg);
    }
}
