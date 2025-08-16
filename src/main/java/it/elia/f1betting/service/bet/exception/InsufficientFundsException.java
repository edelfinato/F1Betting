package it.elia.f1betting.service.bet.exception;

public class InsufficientFundsException extends IllegalArgumentException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}