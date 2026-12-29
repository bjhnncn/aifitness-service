package com.aifitness.service.dto.training;

import java.math.BigDecimal;

public record WorkoutSetRequest(
        Integer reps,
        BigDecimal weightKg,
        Integer durationSeconds,
        BigDecimal distanceMeters) {
}

