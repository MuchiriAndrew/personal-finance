package com.personalfinance.recurringbill.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.recurringbill.entity.RecurringFrequency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateRecurringBillRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull TransactionCategory category,
        @NotNull RecurringFrequency frequency,
        @NotNull LocalDate nextDueDate,
        LocalDate lastPaidDate,
        @NotNull Boolean active,
        @Size(max = 30) String themeColor) {
}
