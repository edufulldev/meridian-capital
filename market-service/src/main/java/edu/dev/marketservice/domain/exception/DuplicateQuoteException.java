package edu.dev.marketservice.domain.exception;

public class DuplicateQuoteException extends DomainException {
    public DuplicateQuoteException(String message) {
        super(message);
    }
}
