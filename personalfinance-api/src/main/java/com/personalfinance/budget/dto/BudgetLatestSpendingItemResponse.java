package com.personalfinance.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BudgetLatestSpendingItemResponse(
        UUID transactionId,
        String counterpartyName,
        String counterpartyAvatarUrl,
        BigDecimal amount,
        LocalDate transactionDate) {
}
