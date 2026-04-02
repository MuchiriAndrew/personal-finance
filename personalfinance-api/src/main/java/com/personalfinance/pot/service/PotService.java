package com.personalfinance.pot.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.personalfinance.pot.dto.CreatePotRequest;
import com.personalfinance.pot.dto.PotAdjustmentRequest;
import com.personalfinance.pot.dto.PotResponse;
import com.personalfinance.pot.dto.PotSummaryResponse;
import com.personalfinance.pot.dto.UpdatePotRequest;
import com.personalfinance.pot.entity.Pot;
import com.personalfinance.pot.repository.PotRepository;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class PotService {

    private final PotRepository potRepository;
    private final UserRepository userRepository;

    public PotService(PotRepository potRepository, UserRepository userRepository) {
        this.potRepository = potRepository;
        this.userRepository = userRepository;
    }

    public PotResponse create(String userEmail, CreatePotRequest request) {
        User user = findUserByEmail(userEmail);
        BigDecimal startingAmount = request.currentAmount() == null ? BigDecimal.ZERO : request.currentAmount();
        Pot pot = new Pot(
                user,
                request.name().trim(),
                request.targetAmount(),
                startingAmount,
                blankToNull(request.themeColor()));
        return toResponse(potRepository.save(pot));
    }

    public List<PotResponse> list(String userEmail) {
        User user = findUserByEmail(userEmail);
        return potRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    public PotResponse findById(String userEmail, UUID potId) {
        User user = findUserByEmail(userEmail);
        return toResponse(findPotByIdAndUser(potId, user));
    }

    public PotResponse update(String userEmail, UUID potId, UpdatePotRequest request) {
        User user = findUserByEmail(userEmail);
        Pot pot = findPotByIdAndUser(potId, user);
        pot.update(
                request.name().trim(),
                request.targetAmount(),
                blankToNull(request.themeColor()));
        return toResponse(potRepository.save(pot));
    }

    public void delete(String userEmail, UUID potId) {
        User user = findUserByEmail(userEmail);
        potRepository.delete(findPotByIdAndUser(potId, user));
    }

    public PotResponse deposit(String userEmail, UUID potId, PotAdjustmentRequest request) {
        User user = findUserByEmail(userEmail);
        Pot pot = findPotByIdAndUser(potId, user);
        pot.deposit(request.amount());
        return toResponse(potRepository.save(pot));
    }

    public PotResponse withdraw(String userEmail, UUID potId, PotAdjustmentRequest request) {
        User user = findUserByEmail(userEmail);
        Pot pot = findPotByIdAndUser(potId, user);
        if (pot.getCurrentAmount().compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance in pot");
        }
        pot.withdraw(request.amount());
        return toResponse(potRepository.save(pot));
    }

    public PotSummaryResponse summary(String userEmail) {
        User user = findUserByEmail(userEmail);
        List<PotResponse> pots = potRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
        BigDecimal totalSaved = potRepository.sumCurrentAmountByUser(user);
        return new PotSummaryResponse(totalSaved, pots.size(), pots);
    }

    private Pot findPotByIdAndUser(UUID potId, User user) {
        return potRepository.findByIdAndUser(potId, user)
                .orElseThrow(() -> new IllegalArgumentException("Pot not found"));
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private PotResponse toResponse(Pot pot) {
        BigDecimal progressPercentage = BigDecimal.ZERO;
        if (pot.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            progressPercentage = pot.getCurrentAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(pot.getTargetAmount(), 2, RoundingMode.HALF_UP);
        }

        return new PotResponse(
                pot.getId(),
                pot.getName(),
                pot.getTargetAmount(),
                pot.getCurrentAmount(),
                progressPercentage,
                pot.getThemeColor(),
                pot.getCreatedAt(),
                pot.getUpdatedAt());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
