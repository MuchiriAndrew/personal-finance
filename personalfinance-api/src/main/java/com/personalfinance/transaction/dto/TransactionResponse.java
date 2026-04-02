package com.personalfinance.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.entity.TransactionType;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        TransactionCategory category,
        BigDecimal amount,
        String counterpartyName,
        String counterpartyAvatarUrl,
        String note,
        LocalDate transactionDate,
        Instant createdAt,
        Instant updatedAt) {
}
