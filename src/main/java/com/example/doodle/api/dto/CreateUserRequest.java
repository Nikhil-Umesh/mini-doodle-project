package com.example.doodle.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Request payload to create a user. */
public record CreateUserRequest(@NotBlank String name, @Email String email) {}
