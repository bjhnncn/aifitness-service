package com.aifitness.service.repository;

import com.aifitness.service.domain.DietPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {

    Optional<DietPlan> findByPlanCode(String planCode);

    boolean existsByPlanCode(String planCode);
}

