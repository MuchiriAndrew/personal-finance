package com.personalfinance.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.entity.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTransactionRequest(
        @NotNull TransactionType type,
        @NotNull TransactionCategory category,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank @Size(max = 150) String counterpartyName,
        @Size(max = 500) String counterpartyAvatarUrl,
        @Size(max = 500) String note,
        @NotNull LocalDate transactionDate) {
}
