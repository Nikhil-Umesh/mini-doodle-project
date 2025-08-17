package com.example.doodle.service;

import com.example.doodle.domain.*;
import com.example.doodle.repo.SlotRepository;
import com.example.doodle.support.Exceptions.BadRequestException;
import com.example.doodle.support.Exceptions.NotFoundException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * SlotService encapsulates slot creation/updating with validation.
 * It enforces no-overlap within a calendar and uses optimistic locking
 * (@Version) on the entity to prevent lost updates.
 * Exposes metrics for created slots.
 */
@Service
public class SlotService {
    private final SlotRepository slots;
    private final Counter slotsCreated;

    public SlotService(SlotRepository slots, MeterRegistry registry) {
        this.slots = slots;
        this.slotsCreated = Counter.builder("doodle_slots_created_total")
                .description("Total slots created").register(registry);
    }

    /** Create a FREE slot after validating time window and overlap. */
    @Transactional
    public Slot create(CalendarEntity calendar, Instant start, Instant end) {
        if (!start.isBefore(end)) throw new BadRequestException("start must be before end");
        if (slots.existsOverlap(calendar.getId(), start, end))
            throw new BadRequestException("slot overlaps existing one");
        Slot s = new Slot();
        s.setCalendar(calendar);
        s.setStart(start);
        s.setEnd(end);
        s.setStatus(SlotStatus.FREE);
        Slot saved = slots.save(s);
        slotsCreated.increment();
        return saved;
    }

    /**
     * Update slot times or status.
     * For time changes we check overlap excluding the current slot id.
     */
    @Transactional
    public Slot update(UUID slotId, Instant newStart, Instant newEnd, SlotStatus status) {
        Slot s = slots.findById(slotId).orElseThrow(() -> new NotFoundException("slot not found"));
        boolean timeChanged = false;
        if (newStart != null) { s.setStart(newStart); timeChanged = true; }
        if (newEnd != null) { s.setEnd(newEnd); timeChanged = true; }
        if (s.getStart() != null && s.getEnd() != null && !s.getStart().isBefore(s.getEnd()))
            throw new BadRequestException("start must be before end");
        if (status != null) s.setStatus(status);
        if (timeChanged) {
            if (slots.existsOverlapExcluding(s.getCalendar().getId(), s.getId(), s.getStart(), s.getEnd())) {
                throw new BadRequestException("slot overlaps existing one");
            }
        }
        return s; // dirty-checked
    }

    /** Delete a slot (in a richer system we'd forbid deletion if a meeting is linked). */
    @Transactional
    public void delete(UUID slotId) {
        Slot s = slots.findById(slotId).orElseThrow(() -> new NotFoundException("slot not found"));
        slots.delete(s);
    }

    /** List slots intersecting a window, optionally filtered by status. */
    public Page<Slot> list(UUID calendarId, Instant from, Instant to, SlotStatus status, Pageable pageable) {
        return slots.findInRange(calendarId, from, to, status, pageable == null ? PageRequest.of(0, 50) : pageable);
    }
}
