package com.example.bankcards.exeption.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.bankcards.dto.ErrorResponse;
import com.example.bankcards.exeption.BalanceNotCorrected;
import com.example.bankcards.exeption.CardNotFoundException;
import com.example.bankcards.exeption.JwtAuthenticationException;
import com.example.bankcards.exeption.OperationNotAllowedException;

@RestControllerAdvice
@Slf4j
public class ExceptionGlobalAdvice {

    @ExceptionHandler(BalanceNotCorrected.class)
    public ResponseEntity<ErrorResponse> balanceNotCorrectedHandler(BalanceNotCorrected ex) {
        log.error("ExceptionGlobalAdvice -> balanceNotCorrectedHandler", ex);
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<ErrorResponse> cardNotFoundExceptionHandler(CardNotFoundException ex) {
        log.error("ExceptionGlobalAdvice -> cardNotFoundExceptionHandler", ex);
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(JwtAuthenticationException.class)
    public ResponseEntity<ErrorResponse> jwtAuthenticationExceptionHandler(JwtAuthenticationException ex) {
        log.error("ExceptionGlobalAdvice -> JwtAuthenticationException", ex);
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(OperationNotAllowedException.class)
    public ResponseEntity<ErrorResponse> operationNotAllowedExceptionHandler(OperationNotAllowedException ex) {
        log.error("ExceptionGlobalAdvice -> OperationNotAllowedException", ex);
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.builder()
                .message(message)
                .build());
    }
}
