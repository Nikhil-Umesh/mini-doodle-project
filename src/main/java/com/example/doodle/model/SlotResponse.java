package com.example.doodle.model;

import com.example.doodle.domain.SlotStatus;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a slot response returned to clients.
 * This record encapsulates the details of a slot, including its unique identifiers,
 * time range, and status.
 *
 * @param id the unique identifier of the slot
 * @param calendarId the unique identifier of the calendar associated with the slot
 * @param start the start timestamp of the slot
 * @param end the end timestamp of the slot
 * @param status the status of the slot, indicating its current state
 */
public record SlotResponse(
        UUID id,
        UUID calendarId,
        Instant start,
        Instant end,
        SlotStatus status
) {}