package com.personalfinance.recurringbill.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.personalfinance.recurringbill.entity.RecurringBill;
import com.personalfinance.recurringbill.entity.RecurringFrequency;
import com.personalfinance.user.entity.User;

public final class RecurringBillSpecifications {

    private RecurringBillSpecifications() {
    }

    public static Specification<RecurringBill> belongsToUser(User user) {
        return (root, query, cb) -> cb.equal(root.get("user"), user);
    }

    public static Specification<RecurringBill> hasFrequency(RecurringFrequency frequency) {
        return (root, query, cb) -> cb.equal(root.get("frequency"), frequency);
    }

    public static Specification<RecurringBill> hasActive(Boolean active) {
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }

    public static Specification<RecurringBill> dueDateGreaterThanOrEqual(LocalDate dueFrom) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("nextDueDate"), dueFrom);
    }

    public static Specification<RecurringBill> dueDateLessThanOrEqual(LocalDate dueTo) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("nextDueDate"), dueTo);
    }

    public static Specification<RecurringBill> searchByName(String search) {
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("name")),
                "%" + search.toLowerCase() + "%");
    }
}
