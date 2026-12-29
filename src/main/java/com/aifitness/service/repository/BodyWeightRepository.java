package com.aifitness.service.repository;

import com.aifitness.service.domain.BodyWeight;
import com.aifitness.service.domain.BodyWeightId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BodyWeightRepository extends JpaRepository<BodyWeight, BodyWeightId> {

    List<BodyWeight> findByIdUserIdAndIdEntryDateBetweenOrderByIdEntryDateAsc(
            Long userId, LocalDate from, LocalDate to);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "INSERT INTO body_weight (user_id, entry_date, weight_kg) "
            + "VALUES (:userId, :entryDate, :weightKg) "
            + "ON DUPLICATE KEY UPDATE weight_kg = :weightKg", nativeQuery = true)
    void upsert(@Param("userId") Long userId, @Param("entryDate") LocalDate entryDate,
                @Param("weightKg") BigDecimal weightKg);
}

