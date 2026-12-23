package com.aifitness.service.dto.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactRequest(@NotBlank @Email String email, @NotBlank String message) {
}

