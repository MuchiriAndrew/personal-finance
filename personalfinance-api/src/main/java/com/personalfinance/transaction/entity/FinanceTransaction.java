package com.personalfinance.transaction.entity;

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
@Table(name = "transactions")
public class FinanceTransaction extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private TransactionCategory category;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "counterparty_name", nullable = false, length = 150)
    private String counterpartyName;

    @Column(name = "counterparty_avatar_url", length = 500)
    private String counterpartyAvatarUrl;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    protected FinanceTransaction() {
    }

    public FinanceTransaction(
            User user,
            TransactionType type,
            TransactionCategory category,
            BigDecimal amount,
            String counterpartyName,
            String counterpartyAvatarUrl,
            String note,
            LocalDate transactionDate) {
        this.user = user;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.counterpartyName = counterpartyName;
        this.counterpartyAvatarUrl = counterpartyAvatarUrl;
        this.note = note;
        this.transactionDate = transactionDate;
    }

    public User getUser() {
        return user;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCounterpartyName() {
        return counterpartyName;
    }

    public String getCounterpartyAvatarUrl() {
        return counterpartyAvatarUrl;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void update(
            TransactionType type,
            TransactionCategory category,
            BigDecimal amount,
            String counterpartyName,
            String counterpartyAvatarUrl,
            String note,
            LocalDate transactionDate) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.counterpartyName = counterpartyName;
        this.counterpartyAvatarUrl = counterpartyAvatarUrl;
        this.note = note;
        this.transactionDate = transactionDate;
    }
}
