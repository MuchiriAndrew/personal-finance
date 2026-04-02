package com.personalfinance.recurringbill.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.recurringbill.entity.RecurringFrequency;

public record RecurringBillResponse(
        UUID id,
        String name,
        BigDecimal amount,
        TransactionCategory category,
        RecurringFrequency frequency,
        LocalDate nextDueDate,
        LocalDate lastPaidDate,
        boolean active,
        String themeColor,
        Instant createdAt,
        Instant updatedAt) {
}
