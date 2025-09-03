package com.example.doodle.model;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;

/**
 * Represents a request to create a new FREE slot.
 * This record contains the start and end times for the slot,
 * with validation constraints to ensure data integrity.
 *
 * @param start the start time of the slot, must not be null
 * @param end the end time of the slot, must not be null and must be in the future or present
 */
public record CreateSlotRequest(
        @NotNull OffsetDateTime start,
        @NotNull @FutureOrPresent OffsetDateTime end
) {}