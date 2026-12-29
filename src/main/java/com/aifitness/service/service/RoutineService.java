package com.aifitness.service.service;

import com.aifitness.service.domain.Routine;
import com.aifitness.service.domain.RoutineEntryData;
import com.aifitness.service.domain.RoutineEntryData.RoutineSetData;
import com.aifitness.service.dto.training.RoutineRequest;
import com.aifitness.service.dto.training.RoutineResponse;
import com.aifitness.service.dto.training.WorkoutEntryRequest;
import com.aifitness.service.dto.training.WorkoutEntryResponse;
import com.aifitness.service.dto.training.WorkoutSetRequest;
import com.aifitness.service.dto.training.WorkoutSetResponse;
import com.aifitness.service.exception.ConflictException;
import com.aifitness.service.exception.ResourceNotFoundException;
import com.aifitness.service.repository.RoutineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoutineService {

    private static final int MAX_ROUTINES_PER_USER = 50;

    private final RoutineRepository routineRepository;

    public RoutineService(RoutineRepository routineRepository) {
        this.routineRepository = routineRepository;
    }

    @Transactional(readOnly = true)
    public List<RoutineResponse> list(Long userId) {
        return routineRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(RoutineService::toResponse)
                .toList();
    }

    public RoutineResponse createOrReplace(Long userId, RoutineRequest request) {
        TrainingValidation.validateEntries(request.entries());

        Optional<Routine> existing = routineRepository.findByUserIdAndName(userId, request.name());
        Routine routine;
        if (existing.isPresent()) {
            routine = existing.get();
        } else {
            long count = routineRepository.countByUserId(userId);
            if (count >= MAX_ROUTINES_PER_USER) {
                throw new ConflictException("Maximum of 50 routines per user reached.");
            }
            routine = new Routine();
            routine.setUserId(userId);
            routine.setName(request.name());
        }
        routine.setEntries(request.entries().stream().map(RoutineService::toEntryData).toList());
        routine = routineRepository.save(routine);
        return toResponse(routine);
    }

    public void delete(Long userId, Long routineId) {
        Routine routine = routineRepository.findByIdAndUserId(routineId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Routine not found."));
        routineRepository.delete(routine);
    }

    private static RoutineEntryData toEntryData(WorkoutEntryRequest entry) {
        List<RoutineSetData> sets = entry.sets().stream()
                .map(RoutineService::toSetData)
                .toList();
        return new RoutineEntryData(entry.exerciseName(), entry.exerciseId(), entry.muscleGroup(), entry.kind(), sets);
    }

    private static RoutineSetData toSetData(WorkoutSetRequest set) {
        return new RoutineSetData(set.reps(), set.weightKg(), set.durationSeconds(), set.distanceMeters());
    }

    private static RoutineResponse toResponse(Routine routine) {
        List<WorkoutEntryResponse> entries = routine.getEntries().stream()
                .map(RoutineService::toEntryResponse)
                .toList();
        return new RoutineResponse(routine.getId(), routine.getName(), entries);
    }

    private static WorkoutEntryResponse toEntryResponse(RoutineEntryData data) {
        List<WorkoutSetResponse> sets = data.sets().stream()
                .map(s -> new WorkoutSetResponse(s.reps(), s.weightKg(), s.durationSeconds(), s.distanceMeters()))
                .toList();
        return new WorkoutEntryResponse(data.exerciseName(), data.exerciseId(), data.muscleGroup(), data.kind(), sets);
    }
}


