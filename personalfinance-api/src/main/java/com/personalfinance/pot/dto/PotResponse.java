package com.personalfinance.pot.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PotResponse(
        UUID id,
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal progressPercentage,
        String themeColor,
        Instant createdAt,
        Instant updatedAt) {
}
