package com.aifitness.service.dto.training;

import com.aifitness.service.domain.ExerciseKind;
import com.aifitness.service.domain.MuscleGroup;

import java.util.List;

public record WorkoutEntryResponse(
        String exerciseName,
        String exerciseId,
        MuscleGroup muscleGroup,
        ExerciseKind kind,
        List<WorkoutSetResponse> sets) {
}

