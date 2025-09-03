package com.example.doodle.api;

import com.example.doodle.domain.*;
import com.example.doodle.model.CreateSlotRequest;
import com.example.doodle.model.SlotResponse;
import com.example.doodle.model.UpdateSlotRequest;
import com.example.doodle.service.*;
import com.example.doodle.support.TimeUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.UUID;

/**
 * REST controller for managing slots in a calendar.
 * Provides endpoints for listing, creating, updating, and deleting slots.
 */
@RestController
public class SlotController {
    private final CalendarService calendars;
    private final SlotService slots;

    /**
     * Constructs a new SlotController with the specified services.
     *
     * @param calendars the service used to manage calendar data
     * @param slots the service used to manage slot data
     */
    public SlotController(CalendarService calendars, SlotService slots) {
        this.calendars = calendars;
        this.slots = slots;
    }

    /**
     * Retrieves a paginated list of slots for a specific calendar that intersect the given time window.
     *
     * @param calendarId the unique identifier of the calendar
     * @param from the start of the time window (inclusive)
     * @param to the end of the time window (exclusive)
     * @param status the status of the slots to filter by (optional)
     * @param page the page number to retrieve (default is 0)
     * @param size the number of items per page (default is 50)
     * @return a paginated list of SlotResponse objects containing slot details
     */
    @GetMapping("/calendars/{calendarId}/slots")
    public Page<SlotResponse> list(@PathVariable UUID calendarId,
                                   @RequestParam OffsetDateTime from,
                                   @RequestParam OffsetDateTime to,
                                   @RequestParam(required = false) SlotStatus status,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "50") int size){
        Page<Slot> p = slots.list(calendarId, from.toInstant(), to.toInstant(), status, PageRequest.of(page, size));
        return p.map(s -> new SlotResponse(s.getId(), s.getCalendar().getId(), s.getStart(), s.getEnd(), s.getStatus()));
    }

    /**
     * Creates a new FREE slot on a specific calendar.
     *
     * @param calendarId the unique identifier of the calendar
     * @param req the request payload containing the details of the slot to be created
     * @return a SlotResponse containing the details of the created slot
     */
    @PostMapping("/calendars/{calendarId}/slots")
    public SlotResponse create(@PathVariable UUID calendarId, @RequestBody @Validated CreateSlotRequest req){
        CalendarEntity cal = calendars.get(calendarId);
        Slot s = slots.create(cal, TimeUtil.toUtc(req.start()), TimeUtil.toUtc(req.end()));
        return new SlotResponse(s.getId(), cal.getId(), s.getStart(), s.getEnd(), s.getStatus());
    }

    /**
     * Updates the times or status of an existing slot.
     *
     * @param slotId the unique identifier of the slot to be updated
     * @param req the request payload containing the updated slot details
     * @return a SlotResponse containing the updated slot details
     */
    @PatchMapping("/slots/{slotId}")
    public SlotResponse update(@PathVariable UUID slotId, @RequestBody UpdateSlotRequest req){
        Slot s = slots.update(slotId,
                req.start()==null?null:req.start().toInstant(),
                req.end()==null?null:req.end().toInstant(),
                req.status());
        return new SlotResponse(s.getId(), s.getCalendar().getId(), s.getStart(), s.getEnd(), s.getStatus());
    }

    /**
     * Deletes a slot by its unique identifier.
     *
     * @param slotId the unique identifier of the slot to be deleted
     */
    @DeleteMapping("/slots/{slotId}")
    public void delete(@PathVariable UUID slotId){ slots.delete(slotId); }
}