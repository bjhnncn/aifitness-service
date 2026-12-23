package com.aifitness.service.controller;

import com.aifitness.service.dto.dietplan.DietPlanResponse;
import com.aifitness.service.service.DietPlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/diet-plans")
public class DietPlanController {

    private final DietPlanService dietPlanService;

    public DietPlanController(DietPlanService dietPlanService) {
        this.dietPlanService = dietPlanService;
    }

    @GetMapping
    public List<DietPlanResponse> listAll() {
        return dietPlanService.listAll();
    }

    @GetMapping("/{planCode}")
    public DietPlanResponse getByPlanCode(@PathVariable String planCode) {
        return dietPlanService.getByPlanCode(planCode);
    }
}

