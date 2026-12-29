package com.aifitness.service.controller;

import com.aifitness.service.dto.training.ProfileRequest;
import com.aifitness.service.dto.training.ProfileResponse;
import com.aifitness.service.security.CurrentUserHolder;
import com.aifitness.service.service.FitnessProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/profile")
public class ProfileController {

    private final FitnessProfileService fitnessProfileService;
    private final CurrentUserHolder currentUserHolder;

    public ProfileController(FitnessProfileService fitnessProfileService, CurrentUserHolder currentUserHolder) {
        this.fitnessProfileService = fitnessProfileService;
        this.currentUserHolder = currentUserHolder;
    }

    @GetMapping
    public ProfileResponse get() {
        return fitnessProfileService.get(currentUserHolder.get());
    }

    @PutMapping
    public ProfileResponse put(@Valid @RequestBody ProfileRequest request) {
        return fitnessProfileService.upsert(currentUserHolder.get(), request);
    }
}

