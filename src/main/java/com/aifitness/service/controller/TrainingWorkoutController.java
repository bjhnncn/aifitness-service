package com.aifitness.service.controller;

import com.aifitness.service.dto.training.WorkoutRequest;
import com.aifitness.service.dto.training.WorkoutResponse;
import com.aifitness.service.security.CurrentUserHolder;
import com.aifitness.service.service.TrainingWorkoutService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Permanent, per-user training workout history (distinct from the legacy
 * calorie-burn {@code WorkoutSession} feature under {@code /internal/workout-sessions}).
 */
@RestController
@RequestMapping("/internal/workouts")
public class TrainingWorkoutController {

    private final TrainingWorkoutService trainingWorkoutService;
    private final CurrentUserHolder currentUserHolder;

    public TrainingWorkoutController(TrainingWorkoutService trainingWorkoutService, CurrentUserHolder currentUserHolder) {
        this.trainingWorkoutService = trainingWorkoutService;
        this.currentUserHolder = currentUserHolder;
    }

    @GetMapping
    public List<WorkoutResponse> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return trainingWorkoutService.list(currentUserHolder.get(), from, to);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutResponse create(@Valid @RequestBody WorkoutRequest request) {
        return trainingWorkoutService.create(currentUserHolder.get(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        trainingWorkoutService.delete(currentUserHolder.get(), id);
    }
}

