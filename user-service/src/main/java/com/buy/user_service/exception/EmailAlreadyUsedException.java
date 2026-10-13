package com.buy.user_service.exception;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException() {
        super("Erreur 409 [Conflict] : Impossible d'utiliser cette adresse email. Réessayez avec un autre mail.");
    }

    public EmailAlreadyUsedException(String msg) {
        super("Erreur 409 [Conflict] : Impossible d'utiliser cette adresse email. Réessayez avec un autre mail : " + msg);
    }
}
