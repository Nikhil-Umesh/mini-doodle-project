package com.example.doodle.model;

import com.example.doodle.domain.SlotStatus;
import java.time.OffsetDateTime;

/**
 * Represents a request to update an existing slot.
 * This record allows partial updates by providing any subset of fields.
 *
 * @param start the new start timestamp of the slot, or null if not updating
 * @param end the new end timestamp of the slot, or null if not updating
 * @param status the new status of the slot, or null if not updating
 */
public record UpdateSlotRequest(OffsetDateTime start, OffsetDateTime end, SlotStatus status) {}