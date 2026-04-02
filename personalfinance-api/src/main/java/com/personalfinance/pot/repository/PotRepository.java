package com.personalfinance.pot.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.personalfinance.pot.entity.Pot;
import com.personalfinance.user.entity.User;

public interface PotRepository extends JpaRepository<Pot, UUID> {

    Optional<Pot> findByIdAndUser(UUID id, User user);

    List<Pot> findByUserOrderByCreatedAtDesc(User user);

    @Query("""
            SELECT COALESCE(SUM(p.currentAmount), 0)
            FROM Pot p
            WHERE p.user = :user
            """)
    BigDecimal sumCurrentAmountByUser(@Param("user") User user);
}
