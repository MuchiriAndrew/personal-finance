package com.personalfinance.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BudgetSummaryResponse(
        LocalDate monthStart,
        BigDecimal totalSpent,
        BigDecimal totalLimit,
        BigDecimal totalRemaining,
        List<BudgetResponse> budgets) {
}
