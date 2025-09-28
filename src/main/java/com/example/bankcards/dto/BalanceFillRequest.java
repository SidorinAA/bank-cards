package com.example.bankcards.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record BalanceFillRequest(Long cardId, @PositiveOrZero BigDecimal balance){
}
