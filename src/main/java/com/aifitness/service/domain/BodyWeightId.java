package com.aifitness.service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class BodyWeightId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "entry_date")
    private LocalDate entryDate;

    public BodyWeightId() {
    }

    public BodyWeightId(Long userId, LocalDate entryDate) {
        this.userId = userId;
        this.entryDate = entryDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BodyWeightId that)) {
            return false;
        }
        return Objects.equals(userId, that.userId) && Objects.equals(entryDate, that.entryDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, entryDate);
    }
}

