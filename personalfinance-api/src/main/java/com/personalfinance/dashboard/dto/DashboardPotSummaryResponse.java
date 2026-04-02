package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardPotSummaryResponse(
        BigDecimal totalSaved,
        int totalPots,
        List<DashboardPotItemResponse> items) {
}
