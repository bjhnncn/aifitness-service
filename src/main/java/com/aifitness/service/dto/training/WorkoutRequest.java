package com.aifitness.service.dto.training;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record WorkoutRequest(
        @NotNull LocalDate date,
        @Size(max = 80) String title,
        @Min(1) @Max(1440) Integer durationMinutes,
        @Min(1) @Max(10) Integer rpe,
        @Size(max = 500) String notes,
        @NotEmpty @Size(max = 30) @Valid List<WorkoutEntryRequest> entries) {
}

