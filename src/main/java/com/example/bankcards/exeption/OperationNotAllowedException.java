package com.example.bankcards.exeption;

public class OperationNotAllowedException extends RuntimeException {
    public OperationNotAllowedException(String message) {
        super(message);
    }
    public OperationNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}
