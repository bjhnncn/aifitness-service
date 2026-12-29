package com.aifitness.service.dto.training;

import java.math.BigDecimal;

public record WorkoutSetResponse(
        Integer reps,
        BigDecimal weightKg,
        Integer durationSeconds,
        BigDecimal distanceMeters) {
}

