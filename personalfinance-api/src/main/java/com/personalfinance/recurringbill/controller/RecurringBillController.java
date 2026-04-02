package com.personalfinance.recurringbill.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.personalfinance.recurringbill.dto.CreateRecurringBillRequest;
import com.personalfinance.recurringbill.dto.MarkRecurringBillPaidRequest;
import com.personalfinance.recurringbill.dto.RecurringBillResponse;
import com.personalfinance.recurringbill.dto.RecurringBillStatus;
import com.personalfinance.recurringbill.dto.RecurringBillSummaryResponse;
import com.personalfinance.recurringbill.dto.UpdateRecurringBillRequest;
import com.personalfinance.recurringbill.entity.RecurringFrequency;
import com.personalfinance.recurringbill.service.RecurringBillService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/v1/recurring-bills")
public class RecurringBillController {

    private final RecurringBillService recurringBillService;

    public RecurringBillController(RecurringBillService recurringBillService) {
        this.recurringBillService = recurringBillService;
    }

    @PostMapping
    public ResponseEntity<RecurringBillResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateRecurringBillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recurringBillService.create(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<Page<RecurringBillResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RecurringFrequency frequency,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) RecurringBillStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueTo,
            @PageableDefault(sort = "nextDueDate", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(recurringBillService.findAll(
                authentication.getName(),
                search,
                frequency,
                active,
                status,
                dueFrom,
                dueTo,
                pageable));
    }

    @GetMapping("/{billId}")
    public ResponseEntity<RecurringBillResponse> getById(
            Authentication authentication,
            @PathVariable UUID billId) {
        return ResponseEntity.ok(recurringBillService.findById(authentication.getName(), billId));
    }

    @PatchMapping("/{billId}")
    public ResponseEntity<RecurringBillResponse> update(
            Authentication authentication,
            @PathVariable UUID billId,
            @Valid @RequestBody UpdateRecurringBillRequest request) {
        return ResponseEntity.ok(recurringBillService.update(authentication.getName(), billId, request));
    }

    @DeleteMapping("/{billId}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable UUID billId) {
        recurringBillService.delete(authentication.getName(), billId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{billId}/mark-paid")
    public ResponseEntity<RecurringBillResponse> markPaid(
            Authentication authentication,
            @PathVariable UUID billId,
            @RequestBody(required = false) MarkRecurringBillPaidRequest request) {
        MarkRecurringBillPaidRequest safeRequest = request == null
                ? new MarkRecurringBillPaidRequest(null)
                : request;
        return ResponseEntity.ok(recurringBillService.markPaid(authentication.getName(), billId, safeRequest));
    }

    @GetMapping("/summary")
    public ResponseEntity<RecurringBillSummaryResponse> summary(Authentication authentication) {
        return ResponseEntity.ok(recurringBillService.summary(authentication.getName()));
    }
}
