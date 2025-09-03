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
     * Service class for managing slots.
     *
     * This class provides methods for creating, updating, deleting, and listing slots.
     * It ensures validation of time windows, prevents overlapping slots, and uses optimistic
     * locking to avoid lost updates. Additionally, it exposes metrics for created slots.
     */
    @Service
    public class SlotService {
        private final SlotRepository slots;
        private final Counter slotsCreated;

        /**
         * Constructor for SlotService.
         *
         * @param slots the repository for managing slot entities
         * @param registry the meter registry for exposing metrics
         */
        public SlotService(SlotRepository slots, MeterRegistry registry) {
            this.slots = slots;
            this.slotsCreated = Counter.builder("doodle_slots_created_total")
                    .description("Total slots created").register(registry);
        }

        /**
         * Creates a new FREE slot after validating the time window and ensuring no overlap.
         *
         * @param calendar the calendar to which the slot belongs
         * @param start the start time of the slot
         * @param end the end time of the slot
         * @return the created Slot entity
         * @throws BadRequestException if the start time is not before the end time or if the slot overlaps with an existing one
         */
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
         * Updates the times or status of an existing slot.
         *
         * Validates time changes to ensure no overlap with other slots, excluding the current slot.
         *
         * @param slotId the ID of the slot to update
         * @param newStart the new start time (optional)
         * @param newEnd the new end time (optional)
         * @param status the new status of the slot (optional)
         * @return the updated Slot entity
         * @throws NotFoundException if the slot with the given ID is not found
         * @throws BadRequestException if the new start time is not before the new end time or if the updated slot overlaps with another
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

        /**
         * Deletes a slot by its ID.
         *
         * @param slotId the ID of the slot to delete
         * @throws NotFoundException if the slot with the given ID is not found
         */
        @Transactional
        public void delete(UUID slotId) {
            Slot s = slots.findById(slotId).orElseThrow(() -> new NotFoundException("slot not found"));
            slots.delete(s);
        }

        /**
         * Lists slots that intersect a given time window, optionally filtered by status.
         *
         * @param calendarId the ID of the calendar to which the slots belong
         * @param from the start of the time window
         * @param to the end of the time window
         * @param status the status to filter by (optional)
         * @param pageable the pagination information (optional, defaults to page 0 with 50 items)
         * @return a paginated list of slots matching the criteria
         */
        public Page<Slot> list(UUID calendarId, Instant from, Instant to, SlotStatus status, Pageable pageable) {
            return slots.findInRange(calendarId, from, to, status, pageable == null ? PageRequest.of(0, 50) : pageable);
        }
    }