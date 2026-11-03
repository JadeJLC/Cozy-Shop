package com.buy.user_service.exception;

public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException() {
        super("Recherchez entre 1 et 50 utilisateurs");
    }

    public InvalidRequestException(String message) {
        super(message);
    }
    
}
