package com.personalfinance.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.personalfinance.common.enumtype.TransactionCategory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBudgetRequest(
        @NotNull TransactionCategory category,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monthlyLimit,
        @Size(max = 30) String themeColor,
        @NotNull LocalDate monthStart) {
}
