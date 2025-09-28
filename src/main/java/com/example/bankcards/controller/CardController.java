package com.example.bankcards.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.dto.StatusUpdateRequest;
import com.example.bankcards.entity.model.CardFilterModel;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.service.CardService;

@RestController
@RequestMapping(value = "/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Управление банковскими картами")
public class CardController {

    private final CardService cardService;
    private final CardMapper cardMapper;

    @PostMapping
    @Operation(summary = "Создание новой карты", description = "Создание новой банковской карты")
    public ResponseEntity<CardDto> create(@Valid @RequestBody CreateCardRequest cardDto) {
        return ResponseEntity.ok(cardService.create(cardDto));
    }

    @PostMapping("/{cardId}/block")
    @PreAuthorize("hasAnyRole('USER')")
    @Operation(summary = "Запрос на блокировку карты", description = "Блокировка банковской карты")
    public ResponseEntity<Void> blockCard(@PathVariable Long cardId) {
        cardService.updateStatusNeedBlocked(cardId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получение карты по ID", description = "Получение информации о карте по её идентификатору")
    public ResponseEntity<CardDto> getById(@PathVariable("id") Long id) {
        return new ResponseEntity<>(cardService.findById(id), HttpStatus.OK);
    }

    @PostMapping("/filter")
    @PreAuthorize("hasAnyRole('USER')")
    @Operation(summary = "Фильтрация и получение всех своих карт пользователем", description = "Фильтрация карт пользователя")
    public ResponseEntity<PageResponse<CardDto>> filterCardsByUser(@RequestBody CardFilterModel filterModel) {
        var page = cardService.filterByUser(filterModel);
        return ResponseEntity.ok(new PageResponse<>(
                page.getTotalElements(),
                page.getTotalPages(),
                cardMapper.toDtoSet(page.getContent())
        ));
    }

    @PostMapping("/admin/filter")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Фильтрация и получение всех карт всех пользователей администратором", description = "Фильтрация карт по всем пользователям")
    public ResponseEntity<PageResponse<CardDto>> filterCardsByAdmin(@RequestBody CardFilterModel filterModel) {
        var page = cardService.filterByAdmin(filterModel);

        return ResponseEntity.ok(new PageResponse<>(
                page.getTotalElements(),
                page.getTotalPages(),
                cardMapper.toDtoSet(page.getContent())
        ));
    }

    @PostMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Изменение статуса карт администратором", description = "Изменение статуса карт")
    public ResponseEntity<Void> updateStatus(
            @RequestBody StatusUpdateRequest request) {
        cardService.updateStatus(request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Удаление карт по id администратором", description = "Удаление карт пользователя")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cardService.deleteById(id);
        return ResponseEntity.ok().build();
    }

}
