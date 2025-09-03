package com.example.doodle.model;

import com.example.doodle.domain.SlotStatus;
import java.time.Instant;
import java.util.List;

/**
 * Represents the aggregated free/busy blocks for a specific time window.
 *
 * @param blocks the list of blocks representing the free/busy status within the time window
 */
public record FreeBusyResponse(List<Block> blocks) {

    /**
     * Represents a single block of time with its start and end timestamps,
     * as well as the status indicating whether the block is free or busy.
     *
     * @param start the start timestamp of the block
     * @param end the end timestamp of the block
     * @param status the status of the block, indicating whether it is free or busy
     */
    public record Block(Instant start, Instant end, SlotStatus status) {}
}