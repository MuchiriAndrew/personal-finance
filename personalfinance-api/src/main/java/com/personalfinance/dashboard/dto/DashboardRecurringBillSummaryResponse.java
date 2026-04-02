package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;

public record DashboardRecurringBillSummaryResponse(
        int paidBillsCount,
        BigDecimal paidBillsAmount,
        int totalUpcomingCount,
        BigDecimal totalUpcomingAmount,
        int dueSoonCount,
        BigDecimal dueSoonAmount) {
}
