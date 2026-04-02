package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;

public record BalanceSummaryResponse(
        BigDecimal currentBalance,
        BigDecimal income,
        BigDecimal expenses) {
}
