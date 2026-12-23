package com.aifitness.service.exception;

public class DietPlanNotFoundException extends RuntimeException {
    public DietPlanNotFoundException(String planCode) {
        super("Unknown diet plan code: " + planCode);
    }
}

