package com.personalfinance.transaction.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.dto.CreateTransactionRequest;
import com.personalfinance.transaction.dto.TransactionResponse;
import com.personalfinance.transaction.dto.UpdateTransactionRequest;
import com.personalfinance.transaction.entity.TransactionType;
import com.personalfinance.transaction.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TransactionCategory category,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(transactionService.findAll(
                authentication.getName(),
                search,
                category,
                type,
                minAmount,
                maxAmount,
                startDate,
                endDate,
                pageable));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> getById(
            Authentication authentication,
            @PathVariable UUID transactionId) {
        return ResponseEntity.ok(transactionService.findById(authentication.getName(), transactionId));
    }

    @PatchMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> update(
            Authentication authentication,
            @PathVariable UUID transactionId,
            @Valid @RequestBody UpdateTransactionRequest request) {
        return ResponseEntity.ok(transactionService.update(authentication.getName(), transactionId, request));
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable UUID transactionId) {
        transactionService.delete(authentication.getName(), transactionId);
        return ResponseEntity.noContent().build();
    }
}
