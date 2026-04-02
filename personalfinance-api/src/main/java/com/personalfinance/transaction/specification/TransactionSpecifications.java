package com.personalfinance.transaction.specification;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.transaction.entity.FinanceTransaction;
import com.personalfinance.transaction.entity.TransactionType;
import com.personalfinance.user.entity.User;

public final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    public static Specification<FinanceTransaction> belongsToUser(User user) {
        return (root, query, cb) -> cb.equal(root.get("user"), user);
    }

    public static Specification<FinanceTransaction> hasCategory(TransactionCategory category) {
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<FinanceTransaction> hasType(TransactionType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    public static Specification<FinanceTransaction> amountGreaterThanOrEqual(BigDecimal minAmount) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("amount"), minAmount);
    }

    public static Specification<FinanceTransaction> amountLessThanOrEqual(BigDecimal maxAmount) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("amount"), maxAmount);
    }

    public static Specification<FinanceTransaction> dateGreaterThanOrEqual(LocalDate startDate) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("transactionDate"), startDate);
    }

    public static Specification<FinanceTransaction> dateLessThanOrEqual(LocalDate endDate) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("transactionDate"), endDate);
    }

    public static Specification<FinanceTransaction> searchByCounterparty(String search) {
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("counterpartyName")),
                "%" + search.toLowerCase() + "%");
    }
}
