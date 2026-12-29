package com.aifitness.service.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Plain (non-JPA) storage shape persisted as JSON inside {@link Routine#getEntries()}.
 * Mirrors the public workout-entry/set JSON contract.
 */
public record RoutineEntryData(
        String exerciseName,
        String exerciseId,
        MuscleGroup muscleGroup,
        ExerciseKind kind,
        List<RoutineSetData> sets) {

    public record RoutineSetData(
            Integer reps,
            BigDecimal weightKg,
            Integer durationSeconds,
            BigDecimal distanceMeters) {
    }
}

