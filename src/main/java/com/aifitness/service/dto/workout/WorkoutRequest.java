package com.aifitness.service.dto.workout;

public record WorkoutRequest(Long userId, double totalCaloriesBurned, long elapsedTimeSeconds) {
}

