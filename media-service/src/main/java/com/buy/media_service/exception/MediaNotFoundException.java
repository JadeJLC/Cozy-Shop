package com.buy.media_service.exception;

public class MediaNotFoundException extends RuntimeException {

    public MediaNotFoundException() {
         super("Impossible de trouver l'image recherchée. Vérifiez les informations et réessayez.");
    }

    public MediaNotFoundException(String message) {
        super("Impossible de trouver l'image recherchée. Vérifiez les informations et réessayez. " + message);
    }
    
}
