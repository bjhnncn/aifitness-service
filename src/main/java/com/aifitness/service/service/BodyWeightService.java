package com.aifitness.service.service;

import com.aifitness.service.domain.BodyWeight;
import com.aifitness.service.dto.training.BodyWeightRequest;
import com.aifitness.service.dto.training.BodyWeightResponse;
import com.aifitness.service.repository.BodyWeightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BodyWeightService {

    private final BodyWeightRepository bodyWeightRepository;

    public BodyWeightService(BodyWeightRepository bodyWeightRepository) {
        this.bodyWeightRepository = bodyWeightRepository;
    }

    @Transactional(readOnly = true)
    public List<BodyWeightResponse> list(Long userId, LocalDate from, LocalDate to) {
        TrainingValidation.validateDateRange(from, to);
        return bodyWeightRepository.findByIdUserIdAndIdEntryDateBetweenOrderByIdEntryDateAsc(userId, from, to)
                .stream()
                .map(BodyWeightService::toResponse)
                .toList();
    }

    public BodyWeightResponse upsert(Long userId, BodyWeightRequest request) {
        bodyWeightRepository.upsert(userId, request.date(), request.weightKg());
        return new BodyWeightResponse(request.date(), request.weightKg());
    }

    private static BodyWeightResponse toResponse(BodyWeight bodyWeight) {
        return new BodyWeightResponse(bodyWeight.getId().getEntryDate(), bodyWeight.getWeightKg());
    }
}

