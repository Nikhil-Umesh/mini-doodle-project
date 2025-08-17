package com.example.doodle.api.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;

/** Create a new FREE slot. */
public record CreateSlotRequest(
        @NotNull OffsetDateTime start,
        @NotNull @FutureOrPresent OffsetDateTime end
) {}
