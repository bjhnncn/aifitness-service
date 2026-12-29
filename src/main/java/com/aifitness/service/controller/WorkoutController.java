package com.aifitness.service.controller;

import com.aifitness.service.dto.workout.WorkoutRequest;
import com.aifitness.service.dto.workout.WorkoutResponse;
import com.aifitness.service.service.WorkoutService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/workout-sessions")
public class WorkoutController {

    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @PostMapping
    public WorkoutResponse create(@RequestBody WorkoutRequest request) {
        return workoutService.save(request);
    }
}

