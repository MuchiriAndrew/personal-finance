package com.personalfinance.budget.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.personalfinance.budget.dto.BudgetLatestSpendingItemResponse;
import com.personalfinance.budget.dto.BudgetResponse;
import com.personalfinance.budget.dto.BudgetSummaryResponse;
import com.personalfinance.budget.dto.CreateBudgetRequest;
import com.personalfinance.budget.dto.UpdateBudgetRequest;
import com.personalfinance.budget.entity.Budget;
import com.personalfinance.budget.repository.BudgetRepository;
import com.personalfinance.transaction.entity.FinanceTransaction;
import com.personalfinance.transaction.entity.TransactionType;
import com.personalfinance.transaction.repository.TransactionRepository;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public BudgetResponse create(String userEmail, CreateBudgetRequest request) {
        User user = findUserByEmail(userEmail);
        LocalDate monthStart = normalizeMonthStart(request.monthStart());
        validateDuplicateBudget(user, request.category(), monthStart, null);

        Budget budget = new Budget(
                user,
                request.category(),
                request.monthlyLimit(),
                blankToNull(request.themeColor()),
                monthStart);
        return toResponse(budgetRepository.save(budget));
    }

    public List<BudgetResponse> listByMonth(String userEmail, LocalDate monthStart) {
        User user = findUserByEmail(userEmail);
        LocalDate normalizedMonthStart = normalizeMonthStart(monthStart);
        return budgetRepository.findByUserAndMonthStartOrderByCreatedAtDesc(user, normalizedMonthStart).stream()
                .map(this::toResponse)
                .toList();
    }

    public BudgetResponse findById(String userEmail, UUID budgetId) {
        User user = findUserByEmail(userEmail);
        return toResponse(findBudgetByIdAndUser(budgetId, user));
    }

    public BudgetResponse update(String userEmail, UUID budgetId, UpdateBudgetRequest request) {
        User user = findUserByEmail(userEmail);
        Budget budget = findBudgetByIdAndUser(budgetId, user);
        LocalDate monthStart = normalizeMonthStart(request.monthStart());
        validateDuplicateBudget(user, request.category(), monthStart, budget);

        budget.update(
                request.category(),
                request.monthlyLimit(),
                blankToNull(request.themeColor()),
                monthStart);
        return toResponse(budgetRepository.save(budget));
    }

    public void delete(String userEmail, UUID budgetId) {
        User user = findUserByEmail(userEmail);
        budgetRepository.delete(findBudgetByIdAndUser(budgetId, user));
    }

    public BudgetSummaryResponse getSummary(String userEmail, LocalDate monthStart) {
        User user = findUserByEmail(userEmail);
        LocalDate normalizedMonthStart = normalizeMonthStart(monthStart);
        List<BudgetResponse> budgets = budgetRepository.findByUserAndMonthStartOrderByCreatedAtDesc(user, normalizedMonthStart).stream()
                .map(this::toResponse)
                .toList();

        BigDecimal totalSpent = budgets.stream()
                .map(BudgetResponse::spent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLimit = budgetRepository.sumLimitByUserAndMonthStart(user, normalizedMonthStart);
        BigDecimal totalRemaining = totalLimit.subtract(totalSpent);
        return new BudgetSummaryResponse(normalizedMonthStart, totalSpent, totalLimit, totalRemaining, budgets);
    }

    public List<BudgetLatestSpendingItemResponse> latestSpending(String userEmail, UUID budgetId, int limit) {
        User user = findUserByEmail(userEmail);
        Budget budget = findBudgetByIdAndUser(budgetId, user);
        LocalDate startDate = budget.getMonthStart();
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return transactionRepository
                .findByUserAndTypeAndCategoryAndTransactionDateBetweenOrderByTransactionDateDescCreatedAtDesc(
                        user,
                        TransactionType.EXPENSE,
                        budget.getCategory(),
                        startDate,
                        endDate,
                        PageRequest.of(0, Math.max(1, limit)))
                .stream()
                .map(this::toLatestSpending)
                .toList();
    }

    private BudgetResponse toResponse(Budget budget) {
        LocalDate startDate = budget.getMonthStart();
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        BigDecimal spent = transactionRepository.sumExpenseByCategoryAndDateRange(
                budget.getUser(),
                budget.getCategory(),
                startDate,
                endDate);
        BigDecimal remaining = budget.getMonthlyLimit().subtract(spent);

        return new BudgetResponse(
                budget.getId(),
                budget.getCategory(),
                budget.getMonthlyLimit(),
                spent,
                remaining,
                budget.getThemeColor(),
                budget.getMonthStart(),
                budget.getCreatedAt(),
                budget.getUpdatedAt());
    }

    private BudgetLatestSpendingItemResponse toLatestSpending(FinanceTransaction transaction) {
        return new BudgetLatestSpendingItemResponse(
                transaction.getId(),
                transaction.getCounterpartyName(),
                transaction.getCounterpartyAvatarUrl(),
                transaction.getAmount(),
                transaction.getTransactionDate());
    }

    private Budget findBudgetByIdAndUser(UUID budgetId, User user) {
        return budgetRepository.findByIdAndUser(budgetId, user)
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private LocalDate normalizeMonthStart(LocalDate monthStart) {
        return monthStart.withDayOfMonth(1);
    }

    private void validateDuplicateBudget(
            User user,
            com.personalfinance.common.enumtype.TransactionCategory category,
            LocalDate monthStart,
            Budget currentBudget) {
        boolean duplicateExists = budgetRepository.existsByUserAndCategoryAndMonthStart(user, category, monthStart);
        if (!duplicateExists) {
            return;
        }

        if (currentBudget == null) {
            throw new IllegalArgumentException("Budget already exists for this category and month");
        }

        boolean sameBudget = currentBudget.getCategory() == category && currentBudget.getMonthStart().equals(monthStart);
        if (!sameBudget) {
            throw new IllegalArgumentException("Budget already exists for this category and month");
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
