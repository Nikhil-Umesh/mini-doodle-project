package com.example.doodle.api;

import com.example.doodle.domain.Meeting;
import com.example.doodle.model.CreateMeetingRequest;
import com.example.doodle.model.MeetingResponse;
import com.example.doodle.service.MeetingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing meetings.
 * Provides endpoints for scheduling and listing meetings.
 */
@RestController
public class MeetingController {
    private final MeetingService meetings;

    /**
     * Constructs a new MeetingController with the specified MeetingService.
     *
     * @param meetings the service used to manage and retrieve meeting data
     */
    public MeetingController(MeetingService meetings) { this.meetings = meetings; }

    /**
     * Schedules a new meeting on a free slot using atomic reservation.
     *
     * @param req the request payload containing the details of the meeting to be scheduled
     * @return a MeetingResponse containing the details of the scheduled meeting
     */
    @PostMapping("/meetings")
    public MeetingResponse create(@RequestBody @Validated CreateMeetingRequest req){
        Meeting m = meetings.schedule(req.slotId(), req.title(), req.description(), req.participants());
        List<String> emails = m.getParticipants().stream().map(p -> p.getEmail()).toList();
        return new MeetingResponse(
                m.getId(), m.getSlot().getId(), m.getSlot().getCalendar().getId(),
                m.getSlot().getStart(), m.getSlot().getEnd(), m.getTitle(), m.getDescription(), emails);
    }

    /**
     * Retrieves a paginated list of meetings for a specific calendar within a given time window.
     *
     * @param calendarId the unique identifier of the calendar
     * @param from the start of the time window to retrieve meetings for
     * @param to the end of the time window to retrieve meetings for
     * @param page the page number to retrieve (default is 0)
     * @param size the number of items per page (default is 50)
     * @return a paginated list of MeetingResponse objects containing meeting details
     */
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