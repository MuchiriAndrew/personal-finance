package com.personalfinance.recurringbill.entity;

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
@Table(name = "recurring_bills")
public class RecurringBill extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private TransactionCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private RecurringFrequency frequency;

    @Column(name = "next_due_date", nullable = false)
    private LocalDate nextDueDate;

    @Column(name = "last_paid_date")
    private LocalDate lastPaidDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "theme_color", length = 30)
    private String themeColor;

    protected RecurringBill() {
    }

    public RecurringBill(
            User user,
            String name,
            BigDecimal amount,
            TransactionCategory category,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            LocalDate lastPaidDate,
            boolean active,
            String themeColor) {
        this.user = user;
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.lastPaidDate = lastPaidDate;
        this.active = active;
        this.themeColor = themeColor;
    }

    public User getUser() {
        return user;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public RecurringFrequency getFrequency() {
        return frequency;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public LocalDate getLastPaidDate() {
        return lastPaidDate;
    }

    public boolean isActive() {
        return active;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public void update(
            String name,
            BigDecimal amount,
            TransactionCategory category,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            LocalDate lastPaidDate,
            boolean active,
            String themeColor) {
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.lastPaidDate = lastPaidDate;
        this.active = active;
        this.themeColor = themeColor;
    }

    public void markPaid(LocalDate paidDate, LocalDate newNextDueDate) {
        this.lastPaidDate = paidDate;
        this.nextDueDate = newNextDueDate;
    }
}
