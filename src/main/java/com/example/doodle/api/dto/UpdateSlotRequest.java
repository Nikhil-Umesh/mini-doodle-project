package com.example.doodle.api.dto;

import com.example.doodle.domain.SlotStatus;
import java.time.OffsetDateTime;

/** Patch an existing slot. Provide any subset of fields to update. */
public record UpdateSlotRequest(OffsetDateTime start, OffsetDateTime end, SlotStatus status) {}
