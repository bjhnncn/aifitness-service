package com.aifitness.service.repository;

import com.aifitness.service.domain.FitnessProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FitnessProfileRepository extends JpaRepository<FitnessProfile, Long> {
}

