package com.example.doodle.api.dto;

import com.example.doodle.domain.SlotStatus;
import java.time.Instant;
import java.util.UUID;

/** Slot representation returned to clients. */
public record SlotResponse(UUID id, UUID calendarId, Instant start, Instant end, SlotStatus status) {}
