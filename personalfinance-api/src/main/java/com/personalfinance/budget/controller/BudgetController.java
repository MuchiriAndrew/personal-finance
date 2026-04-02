package com.personalfinance.budget.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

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

import com.personalfinance.budget.dto.BudgetLatestSpendingItemResponse;
import com.personalfinance.budget.dto.BudgetResponse;
import com.personalfinance.budget.dto.BudgetSummaryResponse;
import com.personalfinance.budget.dto.CreateBudgetRequest;
import com.personalfinance.budget.dto.UpdateBudgetRequest;
import com.personalfinance.budget.service.BudgetService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateBudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetService.create(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<BudgetResponse>> list(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
        return ResponseEntity.ok(budgetService.listByMonth(authentication.getName(), month));
    }

    @GetMapping("/{budgetId}")
    public ResponseEntity<BudgetResponse> getById(
            Authentication authentication,
            @PathVariable UUID budgetId) {
        return ResponseEntity.ok(budgetService.findById(authentication.getName(), budgetId));
    }

    @PatchMapping("/{budgetId}")
    public ResponseEntity<BudgetResponse> update(
            Authentication authentication,
            @PathVariable UUID budgetId,
            @Valid @RequestBody UpdateBudgetRequest request) {
        return ResponseEntity.ok(budgetService.update(authentication.getName(), budgetId, request));
    }

    @DeleteMapping("/{budgetId}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable UUID budgetId) {
        budgetService.delete(authentication.getName(), budgetId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<BudgetSummaryResponse> summary(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
        return ResponseEntity.ok(budgetService.getSummary(authentication.getName(), month));
    }

    @GetMapping("/{budgetId}/transactions")
    public ResponseEntity<List<BudgetLatestSpendingItemResponse>> latestSpending(
            Authentication authentication,
            @PathVariable UUID budgetId,
            @RequestParam(defaultValue = "3") int limit) {
        return ResponseEntity.ok(budgetService.latestSpending(authentication.getName(), budgetId, limit));
    }
}
