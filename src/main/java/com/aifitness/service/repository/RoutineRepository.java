package com.aifitness.service.repository;

import com.aifitness.service.domain.Routine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoutineRepository extends JpaRepository<Routine, Long> {

    List<Routine> findByUserIdOrderByIdDesc(Long userId);

    Optional<Routine> findByUserIdAndName(Long userId, String name);

    Optional<Routine> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}

