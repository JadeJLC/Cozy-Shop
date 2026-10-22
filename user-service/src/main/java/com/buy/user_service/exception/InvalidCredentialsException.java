package com.buy.user_service.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Échec de la tentative de connexion. Vérifiez vos identifiants et réessayez.");
    }

}
