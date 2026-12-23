package com.aifitness.service.service;

import com.aifitness.service.domain.DietPlan;
import com.aifitness.service.dto.dietplan.DietPlanResponse;
import com.aifitness.service.exception.DietPlanNotFoundException;
import com.aifitness.service.repository.DietPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DietPlanService {

    private final DietPlanRepository dietPlanRepository;

    public DietPlanService(DietPlanRepository dietPlanRepository) {
        this.dietPlanRepository = dietPlanRepository;
    }

    public DietPlanResponse getByPlanCode(String planCode) {
        DietPlan plan = dietPlanRepository.findByPlanCode(planCode)
                .orElseThrow(() -> new DietPlanNotFoundException(planCode));
        return toResponse(plan);
    }

    public List<DietPlanResponse> listAll() {
        return dietPlanRepository.findAll().stream().map(DietPlanService::toResponse).toList();
    }

    private static DietPlanResponse toResponse(DietPlan plan) {
        return new DietPlanResponse(plan.getPlanCode(), plan.getTitle(), plan.getMeals().toArray(new String[0]));
    }
}

