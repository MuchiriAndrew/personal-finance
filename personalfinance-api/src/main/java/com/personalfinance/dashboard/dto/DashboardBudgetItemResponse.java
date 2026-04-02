package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.personalfinance.common.enumtype.TransactionCategory;

public record DashboardBudgetItemResponse(
        UUID id,
        TransactionCategory category,
        BigDecimal monthlyLimit,
        BigDecimal spent,
        BigDecimal remaining,
        String themeColor) {
}
