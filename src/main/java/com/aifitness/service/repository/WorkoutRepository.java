package com.aifitness.service.repository;

import com.aifitness.service.domain.Workout;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDescIdDesc(
            Long userId, LocalDate from, LocalDate to, Pageable pageable);

    Optional<Workout> findByIdAndUserId(Long id, Long userId);
}

