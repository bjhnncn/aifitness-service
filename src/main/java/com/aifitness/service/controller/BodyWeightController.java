package com.aifitness.service.controller;

import com.aifitness.service.dto.training.BodyWeightRequest;
import com.aifitness.service.dto.training.BodyWeightResponse;
import com.aifitness.service.security.CurrentUserHolder;
import com.aifitness.service.service.BodyWeightService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/internal/body-weights")
public class BodyWeightController {

    private final BodyWeightService bodyWeightService;
    private final CurrentUserHolder currentUserHolder;

    public BodyWeightController(BodyWeightService bodyWeightService, CurrentUserHolder currentUserHolder) {
        this.bodyWeightService = bodyWeightService;
        this.currentUserHolder = currentUserHolder;
    }

    @GetMapping
    public List<BodyWeightResponse> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return bodyWeightService.list(currentUserHolder.get(), from, to);
    }

    @PutMapping
    public BodyWeightResponse upsert(@Valid @RequestBody BodyWeightRequest request) {
        return bodyWeightService.upsert(currentUserHolder.get(), request);
    }
}

