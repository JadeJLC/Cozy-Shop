package com.buy.user_service.exception;

public class AvatarNotFoundException extends RuntimeException {
    public AvatarNotFoundException() {
        super("Impossible de trouver l'avatar de l'utilisateur. Vérifiez les informations et réessayez.");
    }

    public AvatarNotFoundException(String msg) {
        super("Impossible de trouver l'avatar de l'utilisateur. Vérifiez les informations et réessayez : " + msg);
    }
    
}
