package com.aifitness.service.controller;

import com.aifitness.service.dto.training.RoutineRequest;
import com.aifitness.service.dto.training.RoutineResponse;
import com.aifitness.service.security.CurrentUserHolder;
import com.aifitness.service.service.RoutineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/routines")
public class RoutineController {

    private final RoutineService routineService;
    private final CurrentUserHolder currentUserHolder;

    public RoutineController(RoutineService routineService, CurrentUserHolder currentUserHolder) {
        this.routineService = routineService;
        this.currentUserHolder = currentUserHolder;
    }

    @GetMapping
    public List<RoutineResponse> list() {
        return routineService.list(currentUserHolder.get());
    }

    @PostMapping
    public RoutineResponse createOrReplace(@Valid @RequestBody RoutineRequest request) {
        return routineService.createOrReplace(currentUserHolder.get(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        routineService.delete(currentUserHolder.get(), id);
    }
}

