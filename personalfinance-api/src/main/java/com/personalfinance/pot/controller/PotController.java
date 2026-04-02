package com.personalfinance.pot.controller;

import java.util.List;
import java.util.UUID;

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
import org.springframework.web.bind.annotation.RestController;

import com.personalfinance.pot.dto.CreatePotRequest;
import com.personalfinance.pot.dto.PotAdjustmentRequest;
import com.personalfinance.pot.dto.PotResponse;
import com.personalfinance.pot.dto.PotSummaryResponse;
import com.personalfinance.pot.dto.UpdatePotRequest;
import com.personalfinance.pot.service.PotService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/v1/pots")
public class PotController {

    private final PotService potService;

    public PotController(PotService potService) {
        this.potService = potService;
    }

    @PostMapping
    public ResponseEntity<PotResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreatePotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(potService.create(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<PotResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(potService.list(authentication.getName()));
    }

    @GetMapping("/{potId}")
    public ResponseEntity<PotResponse> getById(
            Authentication authentication,
            @PathVariable UUID potId) {
        return ResponseEntity.ok(potService.findById(authentication.getName(), potId));
    }

    @PatchMapping("/{potId}")
    public ResponseEntity<PotResponse> update(
            Authentication authentication,
            @PathVariable UUID potId,
            @Valid @RequestBody UpdatePotRequest request) {
        return ResponseEntity.ok(potService.update(authentication.getName(), potId, request));
    }

    @DeleteMapping("/{potId}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable UUID potId) {
        potService.delete(authentication.getName(), potId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{potId}/deposit")
    public ResponseEntity<PotResponse> deposit(
            Authentication authentication,
            @PathVariable UUID potId,
            @Valid @RequestBody PotAdjustmentRequest request) {
        return ResponseEntity.ok(potService.deposit(authentication.getName(), potId, request));
    }

    @PostMapping("/{potId}/withdraw")
    public ResponseEntity<PotResponse> withdraw(
            Authentication authentication,
            @PathVariable UUID potId,
            @Valid @RequestBody PotAdjustmentRequest request) {
        return ResponseEntity.ok(potService.withdraw(authentication.getName(), potId, request));
    }

    @GetMapping("/summary")
    public ResponseEntity<PotSummaryResponse> summary(Authentication authentication) {
        return ResponseEntity.ok(potService.summary(authentication.getName()));
    }
}
