package com.example.bank.controller;

import com.example.bank.dto.TransferRequest;
import com.example.bank.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Переводы", description = "Операции перевода денежных средств между пользователями")
public class TransferController {

    private final TransferService service;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Перевести деньги",
            description = "Переводит денежные средства со счёта текущего пользователя на счёт другого пользователя"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Перевод успешно выполнен"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или недостаточно средств"),
            @ApiResponse(responseCode = "401", description = "Пользователь не авторизован"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав"),
            @ApiResponse(responseCode = "404", description = "Получатель или счёт не найден")
    })
    public ResponseEntity<Map<String, String>> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request) {

        Long fromUserId = ((Number) authentication.getPrincipal()).longValue();

        service.transfer(
                fromUserId,
                request.getToUserId(),
                request.getAmount()
        );

        return ResponseEntity.ok(
                Collections.singletonMap("status", "SUCCESS")
        );
    }
}
