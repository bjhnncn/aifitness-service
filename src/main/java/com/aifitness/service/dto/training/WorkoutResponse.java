package com.aifitness.service.dto.training;

import java.time.LocalDate;
import java.util.List;

public record WorkoutResponse(
        Long id,
        LocalDate date,
        String title,
        Integer durationMinutes,
        Integer rpe,
        String notes,
        List<WorkoutEntryResponse> entries) {
}

