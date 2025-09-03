package com.example.doodle.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Represents a request payload to create a new user.
 * This record contains the user's name and email address,
 * with validation constraints to ensure data integrity.
 *
 * @param name the name of the user, must not be blank
 * @param email the email address of the user, must be a valid email format
 */
public record CreateUserRequest(
        @NotBlank String name,
        @Email String email
) {}