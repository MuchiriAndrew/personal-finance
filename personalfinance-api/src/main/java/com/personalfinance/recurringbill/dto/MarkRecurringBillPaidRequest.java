package com.personalfinance.recurringbill.dto;

import java.time.LocalDate;

public record MarkRecurringBillPaidRequest(
        LocalDate paidDate) {
}
