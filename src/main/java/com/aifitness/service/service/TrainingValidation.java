package com.aifitness.service.service;

import com.aifitness.service.dto.training.WorkoutEntryRequest;
import com.aifitness.service.dto.training.WorkoutSetRequest;
import com.aifitness.service.exception.BadRequestException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Cross-field validation shared by workouts and routines (both use the same
 * entry/set JSON shape). Bean Validation annotations on the DTOs cover
 * simple per-field bounds; the rules here need the exercise kind to decide
 * which set fields are required.
 */
final class TrainingValidation {

    static final int MAX_RANGE_DAYS = 366;

    private TrainingValidation() {
    }

    static void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("from and to are required.");
        }
        if (from.isAfter(to)) {
            throw new BadRequestException("from must not be after to.");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_RANGE_DAYS) {
            throw new BadRequestException("The date range must not exceed 366 days.");
        }
    }

    static void validateEntries(List<WorkoutEntryRequest> entries) {
        for (WorkoutEntryRequest entry : entries) {
            for (WorkoutSetRequest set : entry.sets()) {
                validateSet(entry, set);
            }
        }
    }

    private static void validateSet(WorkoutEntryRequest entry, WorkoutSetRequest set) {
        switch (entry.kind()) {
            case STRENGTH -> {
                int reps = set.reps() == null ? 0 : set.reps();
                if (reps < 1 || reps > 500) {
                    throw new BadRequestException(
                            "reps must be between 1 and 500 for STRENGTH sets (exercise: " + entry.exerciseName() + ").");
                }
                BigDecimal weight = set.weightKg() == null ? BigDecimal.ZERO : set.weightKg();
                if (weight.compareTo(BigDecimal.ZERO) < 0 || weight.compareTo(new BigDecimal("1000")) > 0) {
                    throw new BadRequestException(
                            "weightKg must be between 0 and 1000 for STRENGTH sets (exercise: " + entry.exerciseName() + ").");
                }
            }
            case CARDIO -> {
                Integer duration = set.durationSeconds();
                BigDecimal distance = set.distanceMeters();
                boolean hasDuration = duration != null && duration > 0;
                boolean hasDistance = distance != null && distance.compareTo(BigDecimal.ZERO) > 0;
                if (!hasDuration && !hasDistance) {
                    throw new BadRequestException(
                            "CARDIO sets require durationSeconds or distanceMeters greater than 0 (exercise: "
                                    + entry.exerciseName() + ").");
                }
                if (duration != null && duration > 86400) {
                    throw new BadRequestException("durationSeconds must be at most 86400 (exercise: " + entry.exerciseName() + ").");
                }
                if (distance != null && distance.compareTo(new BigDecimal("1000000")) > 0) {
                    throw new BadRequestException("distanceMeters must be at most 1,000,000 (exercise: " + entry.exerciseName() + ").");
                }
            }
            case TIMED -> {
                Integer duration = set.durationSeconds();
                if (duration == null || duration < 1 || duration > 86400) {
                    throw new BadRequestException(
                            "TIMED sets require durationSeconds between 1 and 86400 (exercise: " + entry.exerciseName() + ").");
                }
            }
        }
    }
}

