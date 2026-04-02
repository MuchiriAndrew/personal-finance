package com.personalfinance.dashboard.controller;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.personalfinance.dashboard.dto.DashboardOverviewResponse;
import com.personalfinance.dashboard.service.DashboardService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@Validated
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ResponseEntity<DashboardOverviewResponse> overview(
            Authentication authentication,
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "5") @Min(1) @Max(20) int recentTransactionLimit) {
        return ResponseEntity.ok(dashboardService.getOverview(
                authentication.getName(),
                parseMonth(month),
                recentTransactionLimit));
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("month must use yyyy-MM format");
        }
    }
}
