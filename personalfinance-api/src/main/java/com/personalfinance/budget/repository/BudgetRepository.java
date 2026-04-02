package com.personalfinance.budget.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.personalfinance.budget.entity.Budget;
import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.user.entity.User;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    Optional<Budget> findByIdAndUser(UUID id, User user);

    boolean existsByUserAndCategoryAndMonthStart(User user, TransactionCategory category, LocalDate monthStart);

    List<Budget> findByUserAndMonthStartOrderByCreatedAtDesc(User user, LocalDate monthStart);

    @Query("""
            SELECT COALESCE(SUM(b.monthlyLimit), 0)
            FROM Budget b
            WHERE b.user = :user
              AND b.monthStart = :monthStart
            """)
    BigDecimal sumLimitByUserAndMonthStart(
            @Param("user") User user,
            @Param("monthStart") LocalDate monthStart);
}
