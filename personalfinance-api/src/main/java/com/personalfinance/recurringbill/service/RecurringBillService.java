package com.personalfinance.recurringbill.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.personalfinance.recurringbill.dto.CreateRecurringBillRequest;
import com.personalfinance.recurringbill.dto.MarkRecurringBillPaidRequest;
import com.personalfinance.recurringbill.dto.RecurringBillResponse;
import com.personalfinance.recurringbill.dto.RecurringBillStatus;
import com.personalfinance.recurringbill.dto.RecurringBillSummaryResponse;
import com.personalfinance.recurringbill.dto.UpdateRecurringBillRequest;
import com.personalfinance.recurringbill.entity.RecurringBill;
import com.personalfinance.recurringbill.entity.RecurringFrequency;
import com.personalfinance.recurringbill.repository.RecurringBillRepository;
import com.personalfinance.recurringbill.specification.RecurringBillSpecifications;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class RecurringBillService {

    private final RecurringBillRepository recurringBillRepository;
    private final UserRepository userRepository;

    public RecurringBillService(RecurringBillRepository recurringBillRepository, UserRepository userRepository) {
        this.recurringBillRepository = recurringBillRepository;
        this.userRepository = userRepository;
    }

    public RecurringBillResponse create(String userEmail, CreateRecurringBillRequest request) {
        User user = findUserByEmail(userEmail);
        RecurringBill bill = new RecurringBill(
                user,
                request.name().trim(),
                request.amount(),
                request.category(),
                request.frequency(),
                request.nextDueDate(),
                request.lastPaidDate(),
                request.active() == null || request.active(),
                blankToNull(request.themeColor()));
        return toResponse(recurringBillRepository.save(bill));
    }

    public Page<RecurringBillResponse> findAll(
            String userEmail,
            String search,
            RecurringFrequency frequency,
            Boolean active,
            RecurringBillStatus status,
            LocalDate dueFrom,
            LocalDate dueTo,
            Pageable pageable) {
        User user = findUserByEmail(userEmail);
        Specification<RecurringBill> specification = RecurringBillSpecifications.belongsToUser(user);
        if (search != null && !search.isBlank()) {
            specification = specification.and(RecurringBillSpecifications.searchByName(search.trim()));
        }
        if (frequency != null) {
            specification = specification.and(RecurringBillSpecifications.hasFrequency(frequency));
        }
        if (active != null) {
            specification = specification.and(RecurringBillSpecifications.hasActive(active));
        }
        if (dueFrom != null) {
            specification = specification.and(RecurringBillSpecifications.dueDateGreaterThanOrEqual(dueFrom));
        }
        if (dueTo != null) {
            specification = specification.and(RecurringBillSpecifications.dueDateLessThanOrEqual(dueTo));
        }
        if (status != null) {
            LocalDate today = LocalDate.now();
            LocalDate dueSoonLimit = today.plusDays(7);
            specification = specification.and((root, query, cb) -> switch (status) {
                case DUE_SOON -> cb.and(
                        cb.equal(root.get("active"), true),
                        cb.greaterThanOrEqualTo(root.get("nextDueDate"), today),
                        cb.lessThanOrEqualTo(root.get("nextDueDate"), dueSoonLimit));
                case UPCOMING -> cb.and(
                        cb.equal(root.get("active"), true),
                        cb.greaterThan(root.get("nextDueDate"), dueSoonLimit));
                case OVERDUE -> cb.and(
                        cb.equal(root.get("active"), true),
                        cb.lessThan(root.get("nextDueDate"), today));
            });
        }

        return recurringBillRepository.findAll(specification, pageable).map(this::toResponse);
    }

    public RecurringBillResponse findById(String userEmail, UUID billId) {
        User user = findUserByEmail(userEmail);
        return toResponse(findBillByIdAndUser(billId, user));
    }

    public RecurringBillResponse update(String userEmail, UUID billId, UpdateRecurringBillRequest request) {
        User user = findUserByEmail(userEmail);
        RecurringBill bill = findBillByIdAndUser(billId, user);
        bill.update(
                request.name().trim(),
                request.amount(),
                request.category(),
                request.frequency(),
                request.nextDueDate(),
                request.lastPaidDate(),
                request.active(),
                blankToNull(request.themeColor()));
        return toResponse(recurringBillRepository.save(bill));
    }

    public void delete(String userEmail, UUID billId) {
        User user = findUserByEmail(userEmail);
        recurringBillRepository.delete(findBillByIdAndUser(billId, user));
    }

    public RecurringBillResponse markPaid(String userEmail, UUID billId, MarkRecurringBillPaidRequest request) {
        User user = findUserByEmail(userEmail);
        RecurringBill bill = findBillByIdAndUser(billId, user);
        LocalDate paidDate = request.paidDate() == null ? LocalDate.now() : request.paidDate();
        LocalDate newNextDueDate = calculateNextDueDate(bill.getNextDueDate(), bill.getFrequency());
        bill.markPaid(paidDate, newNextDueDate);
        return toResponse(recurringBillRepository.save(bill));
    }

    public RecurringBillSummaryResponse summary(String userEmail) {
        User user = findUserByEmail(userEmail);
        List<RecurringBill> activeBills = recurringBillRepository.findByUserAndActiveTrue(user);
        LocalDate today = LocalDate.now();
        LocalDate dueSoonLimit = today.plusDays(7);
        YearMonth currentMonth = YearMonth.now();

        List<RecurringBill> paidThisMonth = activeBills.stream()
                .filter(bill -> bill.getLastPaidDate() != null)
                .filter(bill -> YearMonth.from(bill.getLastPaidDate()).equals(currentMonth))
                .toList();

        List<RecurringBill> upcoming = activeBills.stream()
                .filter(bill -> !bill.getNextDueDate().isBefore(today))
                .toList();

        List<RecurringBill> dueSoon = upcoming.stream()
                .filter(bill -> !bill.getNextDueDate().isAfter(dueSoonLimit))
                .toList();

        return new RecurringBillSummaryResponse(
                paidThisMonth.size(),
                sumAmounts(paidThisMonth),
                upcoming.size(),
                sumAmounts(upcoming),
                dueSoon.size(),
                sumAmounts(dueSoon));
    }

    private LocalDate calculateNextDueDate(LocalDate currentDueDate, RecurringFrequency frequency) {
        return switch (frequency) {
            case WEEKLY -> currentDueDate.plusWeeks(1);
            case MONTHLY -> currentDueDate.plusMonths(1);
            case QUARTERLY -> currentDueDate.plusMonths(3);
            case YEARLY -> currentDueDate.plusYears(1);
        };
    }

    private BigDecimal sumAmounts(List<RecurringBill> bills) {
        return bills.stream()
                .map(RecurringBill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private RecurringBill findBillByIdAndUser(UUID billId, User user) {
        return recurringBillRepository.findByIdAndUser(billId, user)
                .orElseThrow(() -> new IllegalArgumentException("Recurring bill not found"));
    }

    private RecurringBillResponse toResponse(RecurringBill bill) {
        return new RecurringBillResponse(
                bill.getId(),
                bill.getName(),
                bill.getAmount(),
                bill.getCategory(),
                bill.getFrequency(),
                bill.getNextDueDate(),
                bill.getLastPaidDate(),
                bill.isActive(),
                bill.getThemeColor(),
                bill.getCreatedAt(),
                bill.getUpdatedAt());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
