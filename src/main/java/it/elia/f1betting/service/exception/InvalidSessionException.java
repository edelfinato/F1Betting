package it.elia.f1betting.service.exception;

public class InvalidSessionException extends IllegalArgumentException {
    
    public InvalidSessionException(String message) {
        super(message);
    }
}