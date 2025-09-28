package com.example.bankcards.dto;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateCardRequest {
    @PositiveOrZero(message = "Balance must be positive or zero")
    private BigDecimal balance = BigDecimal.ZERO;
}
