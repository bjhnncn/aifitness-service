package com.aifitness.service.dto.training;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BodyWeightResponse(LocalDate date, BigDecimal weightKg) {
}

