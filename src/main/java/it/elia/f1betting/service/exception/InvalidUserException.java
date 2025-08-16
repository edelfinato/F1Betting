package it.elia.f1betting.service.exception;

public class InvalidUserException extends IllegalArgumentException {
    
    public InvalidUserException(String message) {
        super(message);
    }
}