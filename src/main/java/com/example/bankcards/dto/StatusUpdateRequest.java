package com.example.bankcards.dto;

import com.example.bankcards.entity.enums.CardStatus;

public record StatusUpdateRequest (
        Long userId,
        Long cardId,
        CardStatus status
){
}
