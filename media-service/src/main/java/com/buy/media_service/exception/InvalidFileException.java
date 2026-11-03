package com.buy.media_service.exception;

public class InvalidFileException extends RuntimeException {

    public InvalidFileException() {
        super("Merci d'ajouter une image valide. Formats autorisés : JPG, PNG, GIF");
    }

    public InvalidFileException(String message) {
        super(message);
    }
    
}
