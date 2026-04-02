package com.personalfinance.dashboard.dto;

import java.util.List;

public record DashboardOverviewResponse(
        String currencyCode,
        String month,
        BalanceSummaryResponse balance,
        DashboardPotSummaryResponse pots,
        DashboardBudgetSummaryResponse budgets,
        DashboardRecurringBillSummaryResponse recurringBills,
        List<RecentTransactionItemResponse> recentTransactions) {
}
