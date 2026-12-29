package com.aifitness.service.service;

import com.aifitness.service.domain.Workout;
import com.aifitness.service.domain.WorkoutEntry;
import com.aifitness.service.domain.WorkoutSet;
import com.aifitness.service.dto.training.WorkoutEntryRequest;
import com.aifitness.service.dto.training.WorkoutEntryResponse;
import com.aifitness.service.dto.training.WorkoutRequest;
import com.aifitness.service.dto.training.WorkoutResponse;
import com.aifitness.service.dto.training.WorkoutSetRequest;
import com.aifitness.service.dto.training.WorkoutSetResponse;
import com.aifitness.service.exception.BadRequestException;
import com.aifitness.service.exception.ResourceNotFoundException;
import com.aifitness.service.repository.WorkoutRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TrainingWorkoutService {

    private static final int MAX_ROWS = 2000;

    private final WorkoutRepository workoutRepository;

    public TrainingWorkoutService(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponse> list(Long userId, LocalDate from, LocalDate to) {
        TrainingValidation.validateDateRange(from, to);
        List<Workout> workouts = workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDescIdDesc(
                userId, from, to, PageRequest.of(0, MAX_ROWS));
        return workouts.stream().map(TrainingWorkoutService::toResponse).toList();
    }

    public WorkoutResponse create(Long userId, WorkoutRequest request) {
        validateWorkoutDate(request.date());
        TrainingValidation.validateEntries(request.entries());

        Workout workout = new Workout();
        workout.setUserId(userId);
        workout.setWorkoutDate(request.date());
        workout.setTitle(request.title());
        workout.setDurationMinutes(request.durationMinutes());
        workout.setRpe(request.rpe());
        workout.setNotes(request.notes());

        int entryPosition = 0;
        for (WorkoutEntryRequest entryRequest : request.entries()) {
            WorkoutEntry entry = new WorkoutEntry();
            entry.setPosition(entryPosition++);
            entry.setExerciseName(entryRequest.exerciseName());
            entry.setExerciseId(entryRequest.exerciseId());
            entry.setMuscleGroup(entryRequest.muscleGroup());
            entry.setKind(entryRequest.kind());

            int setPosition = 0;
            for (WorkoutSetRequest setRequest : entryRequest.sets()) {
                WorkoutSet set = new WorkoutSet();
                set.setPosition(setPosition++);
                set.setReps(setRequest.reps());
                set.setWeightKg(setRequest.weightKg());
                set.setDurationSeconds(setRequest.durationSeconds());
                set.setDistanceMeters(setRequest.distanceMeters());
                entry.addSet(set);
            }
            workout.addEntry(entry);
        }

        workout = workoutRepository.save(workout);
        return toResponse(workout);
    }

    public void delete(Long userId, Long workoutId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found."));
        workoutRepository.delete(workout);
    }

    private static void validateWorkoutDate(LocalDate date) {
        if (date == null) {
            throw new BadRequestException("date is required.");
        }
        if (date.isAfter(LocalDate.now().plusDays(1))) {
            throw new BadRequestException("date must not be more than 1 day in the future.");
        }
    }

    private static WorkoutResponse toResponse(Workout workout) {
        List<WorkoutEntryResponse> entries = workout.getEntries().stream()
                .map(TrainingWorkoutService::toEntryResponse)
                .toList();
        return new WorkoutResponse(
                workout.getId(),
                workout.getWorkoutDate(),
                workout.getTitle(),
                workout.getDurationMinutes(),
                workout.getRpe(),
                workout.getNotes(),
                entries);
    }

    private static WorkoutEntryResponse toEntryResponse(WorkoutEntry entry) {
        List<WorkoutSetResponse> sets = entry.getSets().stream()
                .map(set -> new WorkoutSetResponse(set.getReps(), set.getWeightKg(), set.getDurationSeconds(), set.getDistanceMeters()))
                .toList();
        return new WorkoutEntryResponse(entry.getExerciseName(), entry.getExerciseId(), entry.getMuscleGroup(), entry.getKind(), sets);
    }
}



