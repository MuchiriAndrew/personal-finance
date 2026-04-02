package com.personalfinance.dashboard.service;

import java.math.BigDecimal;
import java.time.YearMonth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.personalfinance.budget.dto.BudgetResponse;
import com.personalfinance.budget.dto.BudgetSummaryResponse;
import com.personalfinance.budget.service.BudgetService;
import com.personalfinance.dashboard.dto.BalanceSummaryResponse;
import com.personalfinance.dashboard.dto.DashboardBudgetItemResponse;
import com.personalfinance.dashboard.dto.DashboardBudgetSummaryResponse;
import com.personalfinance.dashboard.dto.DashboardOverviewResponse;
import com.personalfinance.dashboard.dto.DashboardPotItemResponse;
import com.personalfinance.dashboard.dto.DashboardPotSummaryResponse;
import com.personalfinance.dashboard.dto.DashboardRecurringBillSummaryResponse;
import com.personalfinance.dashboard.dto.RecentTransactionItemResponse;
import com.personalfinance.pot.dto.PotResponse;
import com.personalfinance.pot.dto.PotSummaryResponse;
import com.personalfinance.pot.service.PotService;
import com.personalfinance.recurringbill.dto.RecurringBillSummaryResponse;
import com.personalfinance.recurringbill.service.RecurringBillService;
import com.personalfinance.transaction.dto.TransactionResponse;
import com.personalfinance.transaction.service.TransactionService;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final PotService potService;
    private final RecurringBillService recurringBillService;
    private final String currencyCode;

    public DashboardService(
            UserRepository userRepository,
            TransactionService transactionService,
            BudgetService budgetService,
            PotService potService,
            RecurringBillService recurringBillService,
            @Value("${app.currency.code:KES}") String currencyCode) {
        this.userRepository = userRepository;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.potService = potService;
        this.recurringBillService = recurringBillService;
        this.currencyCode = currencyCode;
    }

    public DashboardOverviewResponse getOverview(String userEmail, YearMonth month, int recentTransactionLimit) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        BigDecimal allTimeIncome = transactionService.getIncomeTotal(user);
        BigDecimal allTimeExpenses = transactionService.getExpenseTotal(user);
        BigDecimal currentBalance = allTimeIncome.subtract(allTimeExpenses);

        BigDecimal monthlyIncome = transactionService.getIncomeTotalForRange(user, month.atDay(1), month.atEndOfMonth());
        BigDecimal monthlyExpenses = transactionService.getExpenseTotalForRange(user, month.atDay(1), month.atEndOfMonth());

        BudgetSummaryResponse budgetSummary = budgetService.getSummary(userEmail, month.atDay(1));
        PotSummaryResponse potSummary = potService.summary(userEmail);
        RecurringBillSummaryResponse recurringBillSummary = recurringBillService.summary(userEmail);

        return new DashboardOverviewResponse(
                currencyCode,
                month.toString(),
                new BalanceSummaryResponse(currentBalance, monthlyIncome, monthlyExpenses),
                mapPotSummary(potSummary),
                mapBudgetSummary(budgetSummary),
                mapRecurringBillSummary(recurringBillSummary),
                transactionService.getRecentTransactions(userEmail, recentTransactionLimit).stream()
                        .map(this::mapRecentTransaction)
                        .toList());
    }

    private DashboardPotSummaryResponse mapPotSummary(PotSummaryResponse summary) {
        return new DashboardPotSummaryResponse(
                summary.totalSaved(),
                summary.totalPots(),
                summary.pots().stream()
                        .map(this::mapPotItem)
                        .toList());
    }

    private DashboardPotItemResponse mapPotItem(PotResponse pot) {
        return new DashboardPotItemResponse(
                pot.id(),
                pot.name(),
                pot.targetAmount(),
                pot.currentAmount(),
                pot.progressPercentage(),
                pot.themeColor());
    }

    private DashboardBudgetSummaryResponse mapBudgetSummary(BudgetSummaryResponse summary) {
        return new DashboardBudgetSummaryResponse(
                summary.totalSpent(),
                summary.totalLimit(),
                summary.totalRemaining(),
                summary.budgets().stream()
                        .map(this::mapBudgetItem)
                        .toList());
    }

    private DashboardBudgetItemResponse mapBudgetItem(BudgetResponse budget) {
        return new DashboardBudgetItemResponse(
                budget.id(),
                budget.category(),
                budget.monthlyLimit(),
                budget.spent(),
                budget.remaining(),
                budget.themeColor());
    }

    private DashboardRecurringBillSummaryResponse mapRecurringBillSummary(RecurringBillSummaryResponse summary) {
        return new DashboardRecurringBillSummaryResponse(
                summary.paidBillsCount(),
                summary.paidBillsAmount(),
                summary.totalUpcomingCount(),
                summary.totalUpcomingAmount(),
                summary.dueSoonCount(),
                summary.dueSoonAmount());
    }

    private RecentTransactionItemResponse mapRecentTransaction(TransactionResponse transaction) {
        return new RecentTransactionItemResponse(
                transaction.id(),
                transaction.counterpartyName(),
                transaction.counterpartyAvatarUrl(),
                transaction.type(),
                transaction.amount(),
                transaction.transactionDate());
    }
}
