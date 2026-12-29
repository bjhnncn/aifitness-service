package com.aifitness.service.dto.training;

import com.aifitness.service.domain.ActivityLevel;
import com.aifitness.service.domain.DietPreference;
import com.aifitness.service.domain.Goal;
import com.aifitness.service.domain.Sex;

import java.math.BigDecimal;

public record ProfileResponse(
        BigDecimal heightCm,
        BigDecimal weightKg,
        Integer age,
        Sex sex,
        ActivityLevel activity,
        Goal goal,
        Integer weeklyWorkoutGoal,
        DietPreference dietPreference) {
}


