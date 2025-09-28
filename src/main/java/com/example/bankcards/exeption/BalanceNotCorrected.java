package com.example.bankcards.exeption;

public class BalanceNotCorrected extends RuntimeException {
    public BalanceNotCorrected(String message) {
        super(message);
    }
    public BalanceNotCorrected(String message, Throwable cause) {
        super(message, cause);
    }
}
