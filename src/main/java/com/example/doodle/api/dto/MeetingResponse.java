package com.example.doodle.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Meeting representation returned to clients. */
public record MeetingResponse(
        UUID id,
        UUID slotId,
        UUID calendarId,
        Instant start,
        Instant end,
        String title,
        String description,
        List<String> participants
) {}
