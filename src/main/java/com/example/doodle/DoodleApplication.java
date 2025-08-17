package com.example.doodle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Mini Doodle application entry point.
 * <p>
 * Starts a Spring Boot application that exposes REST endpoints for
 * time slot management, meeting scheduling and free/busy aggregation.
 * </p>
 */
@SpringBootApplication
public class DoodleApplication {
    public static void main(String[] args) {
        SpringApplication.run(DoodleApplication.class, args);
    }
}
