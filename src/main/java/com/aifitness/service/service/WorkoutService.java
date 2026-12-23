package com.aifitness.service.service;

import com.aifitness.service.domain.WorkoutSession;
import com.aifitness.service.dto.workout.WorkoutRequest;
import com.aifitness.service.dto.workout.WorkoutResponse;
import com.aifitness.service.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class WorkoutService {

    private final WorkoutSessionRepository workoutSessionRepository;

    public WorkoutService(WorkoutSessionRepository workoutSessionRepository) {
        this.workoutSessionRepository = workoutSessionRepository;
    }

    public WorkoutResponse save(WorkoutRequest request) {
        Instant now = Instant.now();
        WorkoutSession session = new WorkoutSession();
        session.setUserId(request.userId());
        session.setTotalCaloriesBurned(request.totalCaloriesBurned());
        session.setElapsedTimeSeconds(request.elapsedTimeSeconds());
        session.setStartedAt(now.minusSeconds(request.elapsedTimeSeconds()));
        session.setEndedAt(now);
        session = workoutSessionRepository.save(session);
        return toResponse(session);
    }

    private static WorkoutResponse toResponse(WorkoutSession session) {
        return new WorkoutResponse(
                session.getId(),
                session.getUserId(),
                session.getStartedAt(),
                session.getEndedAt(),
                session.getTotalCaloriesBurned(),
                session.getElapsedTimeSeconds());
    }
}

