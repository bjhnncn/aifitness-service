package com.aifitness.service.exception;

public class EmailNotFoundException extends RuntimeException {
    public EmailNotFoundException(String email) {
        super("No account found for email: " + email);
    }
}

