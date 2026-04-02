package com.personalfinance.budget.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.personalfinance.common.enumtype.TransactionCategory;

public record BudgetResponse(
        UUID id,
        TransactionCategory category,
        BigDecimal monthlyLimit,
        BigDecimal spent,
        BigDecimal remaining,
        String themeColor,
        LocalDate monthStart,
        Instant createdAt,
        Instant updatedAt) {
}
