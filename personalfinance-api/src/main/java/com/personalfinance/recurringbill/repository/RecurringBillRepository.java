package com.personalfinance.recurringbill.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.personalfinance.recurringbill.entity.RecurringBill;
import com.personalfinance.user.entity.User;

public interface RecurringBillRepository extends JpaRepository<RecurringBill, UUID>, JpaSpecificationExecutor<RecurringBill> {

    Optional<RecurringBill> findByIdAndUser(UUID id, User user);

    List<RecurringBill> findByUserAndActiveTrue(User user);

    @Query("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM RecurringBill r
            WHERE r.user = :user
              AND r.active = true
              AND r.nextDueDate BETWEEN :startDate AND :endDate
            """)
    BigDecimal sumActiveDueAmountBetween(
            @Param("user") User user,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
