package com.aifitness.service.dto.training;

import java.util.List;

public record RoutineResponse(Long id, String name, List<WorkoutEntryResponse> entries) {
}

