package com.example.doodle.api.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

/** Schedule a meeting on a FREE slot. */
public record CreateMeetingRequest(
        @NotNull UUID slotId,
        @NotBlank String title,
        String description,
        @NotNull @Size(min = 1) List<@Email String> participants
) {}
