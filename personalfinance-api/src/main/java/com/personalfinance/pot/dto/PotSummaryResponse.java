package com.personalfinance.pot.dto;

import java.math.BigDecimal;
import java.util.List;

public record PotSummaryResponse(
        BigDecimal totalSaved,
        int totalPots,
        List<PotResponse> pots) {
}
