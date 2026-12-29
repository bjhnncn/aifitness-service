package com.aifitness.service.dto.training;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BodyWeightRequest(
        @NotNull LocalDate date,
        @NotNull @DecimalMin("25") @DecimalMax("300") BigDecimal weightKg) {
}

