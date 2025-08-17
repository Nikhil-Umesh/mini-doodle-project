package com.example.doodle.api.dto;

import com.example.doodle.domain.SlotStatus;
import java.time.Instant;
import java.util.List;

/** Aggregated free/busy blocks for a window. */
public record FreeBusyResponse(List<Block> blocks) {
    public record Block(Instant start, Instant end, SlotStatus status) {}
}
