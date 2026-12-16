package edu.dev.portfolioservice.domain.exception;

public class ValidationException extends BusinessException {
    public ValidationException(String message) {
        super(message);
    }
}
