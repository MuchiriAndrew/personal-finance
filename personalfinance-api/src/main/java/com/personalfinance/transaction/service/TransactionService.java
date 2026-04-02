package com.personalfinance.transaction.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.dto.CreateTransactionRequest;
import com.personalfinance.transaction.dto.TransactionResponse;
import com.personalfinance.transaction.dto.UpdateTransactionRequest;
import com.personalfinance.transaction.entity.FinanceTransaction;
import com.personalfinance.transaction.entity.TransactionType;
import com.personalfinance.transaction.repository.TransactionRepository;
import com.personalfinance.transaction.specification.TransactionSpecifications;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public TransactionResponse create(String userEmail, CreateTransactionRequest request) {
        User user = findUserByEmail(userEmail);
        FinanceTransaction transaction = new FinanceTransaction(
                user,
                request.type(),
                request.category(),
                request.amount(),
                request.counterpartyName().trim(),
                blankToNull(request.counterpartyAvatarUrl()),
                blankToNull(request.note()),
                request.transactionDate());
        return toResponse(transactionRepository.save(transaction));
    }

    public Page<TransactionResponse> findAll(
            String userEmail,
            String search,
            TransactionCategory category,
            TransactionType type,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        User user = findUserByEmail(userEmail);
        Specification<FinanceTransaction> specification = TransactionSpecifications.belongsToUser(user);
        if (search != null && !search.isBlank()) {
            specification = specification.and(TransactionSpecifications.searchByCounterparty(search.trim()));
        }
        if (category != null) {
            specification = specification.and(TransactionSpecifications.hasCategory(category));
        }
        if (type != null) {
            specification = specification.and(TransactionSpecifications.hasType(type));
        }
        if (minAmount != null) {
            specification = specification.and(TransactionSpecifications.amountGreaterThanOrEqual(minAmount));
        }
        if (maxAmount != null) {
            specification = specification.and(TransactionSpecifications.amountLessThanOrEqual(maxAmount));
        }
        if (startDate != null) {
            specification = specification.and(TransactionSpecifications.dateGreaterThanOrEqual(startDate));
        }
        if (endDate != null) {
            specification = specification.and(TransactionSpecifications.dateLessThanOrEqual(endDate));
        }

        return transactionRepository.findAll(specification, pageable).map(this::toResponse);
    }

    public TransactionResponse findById(String userEmail, UUID transactionId) {
        User user = findUserByEmail(userEmail);
        return toResponse(findTransactionByIdAndUser(transactionId, user));
    }

    public TransactionResponse update(String userEmail, UUID transactionId, UpdateTransactionRequest request) {
        User user = findUserByEmail(userEmail);
        FinanceTransaction transaction = findTransactionByIdAndUser(transactionId, user);
        transaction.update(
                request.type(),
                request.category(),
                request.amount(),
                request.counterpartyName().trim(),
                blankToNull(request.counterpartyAvatarUrl()),
                blankToNull(request.note()),
                request.transactionDate());
        return toResponse(transactionRepository.save(transaction));
    }

    public void delete(String userEmail, UUID transactionId) {
        User user = findUserByEmail(userEmail);
        FinanceTransaction transaction = findTransactionByIdAndUser(transactionId, user);
        transactionRepository.delete(transaction);
    }

    public BigDecimal getIncomeTotalForRange(User user, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.sumAmountByTypeAndDateRange(user, TransactionType.INCOME, startDate, endDate);
    }

    public BigDecimal getExpenseTotalForRange(User user, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.sumAmountByTypeAndDateRange(user, TransactionType.EXPENSE, startDate, endDate);
    }

    public BigDecimal getIncomeTotal(User user) {
        return transactionRepository.sumAmountByType(user, TransactionType.INCOME);
    }

    public BigDecimal getExpenseTotal(User user) {
        return transactionRepository.sumAmountByType(user, TransactionType.EXPENSE);
    }

    public BigDecimal getExpenseTotalByCategoryForRange(
            User user,
            TransactionCategory category,
            LocalDate startDate,
            LocalDate endDate) {
        return transactionRepository.sumExpenseByCategoryAndDateRange(user, category, startDate, endDate);
    }

    public List<TransactionResponse> getRecentTransactions(String userEmail, int limit) {
        User user = findUserByEmail(userEmail);
        return transactionRepository.findByUserOrderByTransactionDateDescCreatedAtDesc(
                user,
                PageRequest.of(0, Math.max(1, limit)))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private FinanceTransaction findTransactionByIdAndUser(UUID transactionId, User user) {
        return transactionRepository.findByIdAndUser(transactionId, user)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    private TransactionResponse toResponse(FinanceTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getAmount(),
                transaction.getCounterpartyName(),
                transaction.getCounterpartyAvatarUrl(),
                transaction.getNote(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
