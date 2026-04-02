package com.personalfinance.pot.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PotAdjustmentRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @Size(max = 500) String note) {
}
