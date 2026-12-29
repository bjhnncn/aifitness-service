package com.aifitness.service.dto.training;

import com.aifitness.service.domain.ActivityLevel;
import com.aifitness.service.domain.AvoidArea;
import com.aifitness.service.domain.DietPreference;
import com.aifitness.service.domain.ExperienceLevel;
import com.aifitness.service.domain.Goal;
import com.aifitness.service.domain.Sex;
import com.aifitness.service.domain.TrainingPlace;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ProfileRequest(
        @NotNull @DecimalMin("100") @DecimalMax("250") BigDecimal heightCm,
        @NotNull @DecimalMin("25") @DecimalMax("300") BigDecimal weightKg,
        @NotNull @Min(14) @Max(100) Integer age,
        @NotNull Sex sex,
        @NotNull ActivityLevel activity,
        @NotNull Goal goal,
        @NotNull @Min(1) @Max(14) Integer weeklyWorkoutGoal,
        DietPreference dietPreference,
        ExperienceLevel experienceLevel,
        TrainingPlace trainingPlace,
        @Min(20) @Max(120) Integer sessionMinutes,
        List<AvoidArea> avoidAreas) {
}



