package com.example.bankcards.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import com.example.bankcards.entity.enums.CardStatus;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cards")
@Data
@EqualsAndHashCode(callSuper = false)
public class Card extends BaseEntity {

    @NotNull
    @Column(name = "card_number", unique = true)
    private String cardNumber;

    @NotBlank
    @Column(name ="card_owner")
    private String cardHolder;

    @NotNull
    @Column(name = "exiry_date")
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CardStatus status;

    @NotNull
    @Column(name = "balance")
    @PositiveOrZero(message = "Balance must be positive or zero")
    private BigDecimal balance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

}
