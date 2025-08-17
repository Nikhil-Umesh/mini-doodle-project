package com.example.doodle.api;

import com.example.doodle.api.dto.FreeBusyResponse;
import com.example.doodle.domain.Slot;
import com.example.doodle.service.SlotService;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Free/Busy aggregation for a calendar.
 * For simplicity, this returns the raw slots sorted by start.
 */
@RestController
public class CalendarController {
    private final SlotService slots;
    public CalendarController(SlotService slots) { this.slots = slots; }

    @GetMapping("/calendars/{calendarId}/free-busy")
    public FreeBusyResponse freeBusy(@PathVariable java.util.UUID calendarId,
                                     @RequestParam OffsetDateTime from,
                                     @RequestParam OffsetDateTime to){
        var page = slots.list(calendarId, from.toInstant(), to.toInstant(), null, null);
        var blocks = page.getContent().stream()
                .sorted(Comparator.comparing(Slot::getStart))
                .map(s -> new FreeBusyResponse.Block(s.getStart(), s.getEnd(), s.getStatus()))
                .collect(Collectors.toList());
        return new FreeBusyResponse(blocks);
    }
}
