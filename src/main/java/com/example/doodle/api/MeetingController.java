package com.example.doodle.api;

import com.example.doodle.api.dto.*;
import com.example.doodle.domain.Meeting;
import com.example.doodle.service.MeetingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Meeting endpoints for scheduling and listing.
 */
@RestController
public class MeetingController {
    private final MeetingService meetings;
    public MeetingController(MeetingService meetings) { this.meetings = meetings; }

    /** Schedule a meeting on a FREE slot using atomic reservation. */
    @PostMapping("/meetings")
    public MeetingResponse create(@RequestBody @Validated CreateMeetingRequest req){
        Meeting m = meetings.schedule(req.slotId(), req.title(), req.description(), req.participants());
        List<String> emails = m.getParticipants().stream().map(p -> p.getEmail()).toList();
        return new MeetingResponse(
                m.getId(), m.getSlot().getId(), m.getSlot().getCalendar().getId(),
                m.getSlot().getStart(), m.getSlot().getEnd(), m.getTitle(), m.getDescription(), emails);
    }

    /** List meetings for a calendar in a window. */
    @GetMapping("/calendars/{calendarId}/meetings")
    public Page<MeetingResponse> list(@PathVariable UUID calendarId,
                                      @RequestParam OffsetDateTime from,
                                      @RequestParam OffsetDateTime to,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "50") int size){
        Page<Meeting> p = meetings.list(calendarId, from.toInstant(), to.toInstant(), PageRequest.of(page, size));
        return p.map(m -> new MeetingResponse(
                m.getId(), m.getSlot().getId(), m.getSlot().getCalendar().getId(),
                m.getSlot().getStart(), m.getSlot().getEnd(), m.getTitle(), m.getDescription(),
                m.getParticipants().stream().map(x->x.getEmail()).toList()
        ));
    }
}
