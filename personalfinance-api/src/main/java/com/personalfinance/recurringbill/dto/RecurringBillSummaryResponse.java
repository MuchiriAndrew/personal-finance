package com.personalfinance.recurringbill.dto;

import java.math.BigDecimal;

public record RecurringBillSummaryResponse(
        int paidBillsCount,
        BigDecimal paidBillsAmount,
        int totalUpcomingCount,
        BigDecimal totalUpcomingAmount,
        int dueSoonCount,
        BigDecimal dueSoonAmount) {
}
