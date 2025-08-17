package com.example.doodle.api;

import com.example.doodle.api.dto.*;
import com.example.doodle.domain.*;
import com.example.doodle.service.*;
import com.example.doodle.support.TimeUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.UUID;

/**
 * Slot endpoints for CRUD operations on calendar availability.
 */
@RestController
public class SlotController {
    private final CalendarService calendars;
    private final SlotService slots;

    public SlotController(CalendarService calendars, SlotService slots) {
        this.calendars = calendars; this.slots = slots;
    }

    /** List slots that intersect the [from,to) window. */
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

    /** Create a FREE slot on a calendar. */
    @PostMapping("/calendars/{calendarId}/slots")
    public SlotResponse create(@PathVariable UUID calendarId, @RequestBody @Validated CreateSlotRequest req){
        CalendarEntity cal = calendars.get(calendarId);
        Slot s = slots.create(cal, TimeUtil.toUtc(req.start()), TimeUtil.toUtc(req.end()));
        return new SlotResponse(s.getId(), cal.getId(), s.getStart(), s.getEnd(), s.getStatus());
    }

    /** Patch a slot's times or status. */
    @PatchMapping("/slots/{slotId}")
    public SlotResponse update(@PathVariable UUID slotId, @RequestBody UpdateSlotRequest req){
        Slot s = slots.update(slotId,
                req.start()==null?null:req.start().toInstant(),
                req.end()==null?null:req.end().toInstant(),
                req.status());
        return new SlotResponse(s.getId(), s.getCalendar().getId(), s.getStart(), s.getEnd(), s.getStatus());
    }

    /** Delete a slot by id. */
    @DeleteMapping("/slots/{slotId}")
    public void delete(@PathVariable UUID slotId){ slots.delete(slotId); }
}
