package com.aifitness.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AifitnessServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AifitnessServiceApplication.class, args);
    }
}

