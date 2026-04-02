package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardBudgetSummaryResponse(
        BigDecimal totalSpent,
        BigDecimal totalLimit,
        BigDecimal totalRemaining,
        List<DashboardBudgetItemResponse> items) {
}
