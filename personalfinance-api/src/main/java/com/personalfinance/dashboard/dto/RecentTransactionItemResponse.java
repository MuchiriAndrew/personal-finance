package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.personalfinance.transaction.entity.TransactionType;

public record RecentTransactionItemResponse(
        UUID id,
        String counterpartyName,
        String counterpartyAvatarUrl,
        TransactionType type,
        BigDecimal amount,
        LocalDate transactionDate) {
}
