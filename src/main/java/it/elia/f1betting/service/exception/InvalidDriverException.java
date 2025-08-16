package it.elia.f1betting.service.exception;

public class InvalidDriverException extends IllegalArgumentException {
    
    public InvalidDriverException(String message) {
        super(message);
    }
}