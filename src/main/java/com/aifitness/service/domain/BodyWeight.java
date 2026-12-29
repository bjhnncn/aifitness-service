package com.aifitness.service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "body_weight")
public class BodyWeight {

    @EmbeddedId
    private BodyWeightId id;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 1)
    private BigDecimal weightKg;

    public BodyWeight() {
    }

    public BodyWeight(BodyWeightId id, BigDecimal weightKg) {
        this.id = id;
        this.weightKg = weightKg;
    }

    public BodyWeightId getId() {
        return id;
    }

    public void setId(BodyWeightId id) {
        this.id = id;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }
}

