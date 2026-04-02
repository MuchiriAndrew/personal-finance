package com.personalfinance.transaction.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.entity.FinanceTransaction;
import com.personalfinance.transaction.entity.TransactionType;
import com.personalfinance.user.entity.User;

public interface TransactionRepository extends JpaRepository<FinanceTransaction, UUID>, JpaSpecificationExecutor<FinanceTransaction> {

    Optional<FinanceTransaction> findByIdAndUser(UUID id, User user);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM FinanceTransaction t
            WHERE t.user = :user
              AND t.type = :type
            """)
    BigDecimal sumAmountByType(
            @Param("user") User user,
            @Param("type") TransactionType type);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM FinanceTransaction t
            WHERE t.user = :user
              AND t.type = :type
              AND t.transactionDate BETWEEN :startDate AND :endDate
            """)
    BigDecimal sumAmountByTypeAndDateRange(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM FinanceTransaction t
            WHERE t.user = :user
              AND t.type = com.personalfinance.transaction.entity.TransactionType.EXPENSE
              AND t.category = :category
              AND t.transactionDate BETWEEN :startDate AND :endDate
            """)
    BigDecimal sumExpenseByCategoryAndDateRange(
            @Param("user") User user,
            @Param("category") TransactionCategory category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<FinanceTransaction> findByUserAndTypeAndCategoryAndTransactionDateBetweenOrderByTransactionDateDescCreatedAtDesc(
            User user,
            TransactionType type,
            TransactionCategory category,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);

    List<FinanceTransaction> findByUserOrderByTransactionDateDescCreatedAtDesc(User user, Pageable pageable);
}
