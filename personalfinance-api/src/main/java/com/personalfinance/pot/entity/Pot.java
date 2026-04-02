package com.personalfinance.pot.entity;

import java.math.BigDecimal;

import com.personalfinance.common.entity.BaseAuditableEntity;
import com.personalfinance.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pots")
public class Pot extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "current_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentAmount;

    @Column(name = "theme_color", length = 30)
    private String themeColor;

    protected Pot() {
    }

    public Pot(User user, String name, BigDecimal targetAmount, BigDecimal currentAmount, String themeColor) {
        this.user = user;
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.themeColor = themeColor;
    }

    public User getUser() {
        return user;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public void update(String name, BigDecimal targetAmount, String themeColor) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.themeColor = themeColor;
    }

    public void deposit(BigDecimal amount) {
        this.currentAmount = this.currentAmount.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        this.currentAmount = this.currentAmount.subtract(amount);
    }
}
