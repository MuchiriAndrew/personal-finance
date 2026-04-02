package com.personalfinance.budget.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.personalfinance.common.entity.BaseAuditableEntity;
import com.personalfinance.common.enumtype.TransactionCategory;
import com.personalfinance.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "budgets")
public class Budget extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private TransactionCategory category;

    @Column(name = "monthly_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyLimit;

    @Column(name = "theme_color", length = 30)
    private String themeColor;

    @Column(name = "month_start", nullable = false)
    private LocalDate monthStart;

    protected Budget() {
    }

    public Budget(
            User user,
            TransactionCategory category,
            BigDecimal monthlyLimit,
            String themeColor,
            LocalDate monthStart) {
        this.user = user;
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.themeColor = themeColor;
        this.monthStart = monthStart;
    }

    public User getUser() {
        return user;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public LocalDate getMonthStart() {
        return monthStart;
    }

    public void update(
            TransactionCategory category,
            BigDecimal monthlyLimit,
            String themeColor,
            LocalDate monthStart) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.themeColor = themeColor;
        this.monthStart = monthStart;
    }
}
