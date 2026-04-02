package com.personalfinance.dashboard.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DashboardPotItemResponse(
        UUID id,
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal progressPercentage,
        String themeColor) {
}
