package com.example.bankcards.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;

import java.util.List;
import java.util.Set;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CardMapper {

    Card toEntity(CardDto cardDto);

    @Mapping(target = "userId", source = "user.id")
    CardDto toDto(Card card);

    Set<CardDto> toDtoSet(List<Card> cards);

}
