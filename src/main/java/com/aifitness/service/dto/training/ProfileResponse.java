package com.aifitness.service.dto.training;

import com.aifitness.service.domain.ActivityLevel;
import com.aifitness.service.domain.AvoidArea;
import com.aifitness.service.domain.DietPreference;
import com.aifitness.service.domain.ExperienceLevel;
import com.aifitness.service.domain.Goal;
import com.aifitness.service.domain.Sex;
import com.aifitness.service.domain.TrainingPlace;

import java.math.BigDecimal;
import java.util.List;

public record ProfileResponse(
        BigDecimal heightCm,
        BigDecimal weightKg,
        Integer age,
        Sex sex,
        ActivityLevel activity,
        Goal goal,
        Integer weeklyWorkoutGoal,
        DietPreference dietPreference,
        ExperienceLevel experienceLevel,
        TrainingPlace trainingPlace,
        Integer sessionMinutes,
        List<AvoidArea> avoidAreas) {
}



