package com.aifitness.service.dto.training;

import com.aifitness.service.domain.ExerciseKind;
import com.aifitness.service.domain.MuscleGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record WorkoutEntryRequest(
        @NotBlank @Size(max = 80) String exerciseName,
        @Size(max = 40) String exerciseId,
        @NotNull MuscleGroup muscleGroup,
        @NotNull ExerciseKind kind,
        @NotEmpty @Size(max = 50) @Valid List<WorkoutSetRequest> sets) {
}

