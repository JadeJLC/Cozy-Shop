package com.buy.user_service.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Erreur 401 [Unauthorized] : Échec de la tentative de connexion. Vérifiez vos identifiants et réessayez.");
    }

}
