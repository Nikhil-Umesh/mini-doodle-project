package com.example.doodle.api.dto;

import java.util.UUID;

/** Response payload representing a user and their calendar id. */
public record UserResponse(UUID id, String name, String email, UUID calendarId) {}
