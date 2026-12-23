package com.aifitness.service.dto.workout;

import java.time.Instant;

public record WorkoutResponse(
        Long id,
        Long userId,
        Instant startedAt,
        Instant endedAt,
        double totalCaloriesBurned,
        long elapsedTimeSeconds) {
}

