package com.personalfinance.pot.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdatePotRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @DecimalMin(value = "0.01") BigDecimal targetAmount,
        @Size(max = 30) String themeColor) {
}
