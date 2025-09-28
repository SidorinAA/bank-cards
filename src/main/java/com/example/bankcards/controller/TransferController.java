package com.example.bankcards.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.bankcards.dto.BalanceFillRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.service.CardService;

@RestController
@RequestMapping(value = "/api/v1/transfer")
@RequiredArgsConstructor
@Tag(name = "Transfer money", description = "Перевод средств карт между банковскими картами")
public class TransferController {

    private final CardService cardService;

    @PostMapping
    @Operation(summary = "Перевод денег между своими счетами пользователем", description = "Перевод денег")
    public ResponseEntity<Void> transfer(
            @Valid @RequestBody TransferRequest request) {
        cardService.transfer(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/fill")
    @Operation(summary = "Пополнение своего баланса пользователем", description = "Перевод денег")
    public ResponseEntity<Void> balanceFill(
            @Valid @RequestBody BalanceFillRequest request) {
        cardService.updateBalance(request);
        return ResponseEntity.ok().build();
    }

}
