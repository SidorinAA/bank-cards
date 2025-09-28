package com.example.bankcards.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.example.bankcards.entity.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardDto {

    private Long id;

    private String cardNumber;

    @NotBlank(message = "Card holder is required")
    private String cardHolder;

    @NotNull(message = "Expiry date is required")
    @JsonFormat(pattern = "MM/yy")
    private LocalDate expiryDate;

    private CardStatus status;

    private BigDecimal balance;

    private Long userId;
}
