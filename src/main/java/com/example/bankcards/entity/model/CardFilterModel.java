package com.example.bankcards.entity.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardFilterModel {

    @NotNull(message= "Page must be set")
    @Builder.Default
    private PageModel page =  new PageModel(0, 10);

    private Long id;

    private String cardNumber;

    private String cardHolder;

    private LocalDate expiryDate;

    private CardStatus status;

    private BigDecimal balance;

    private User user;
}
