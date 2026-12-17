package edu.dev.orderservice.domain.exception;

public class ValidationException extends BusinessException {
    public ValidationException(String message) {
        super(message);
    }
}
