package com.example.doodle.service;

    import com.example.doodle.domain.*;
    import com.example.doodle.repo.*;
    import com.example.doodle.support.Exceptions.BadRequestException;
    import com.example.doodle.support.Exceptions.NotFoundException;
    import io.micrometer.core.instrument.Counter;
    import io.micrometer.core.instrument.MeterRegistry;
    import io.micrometer.core.instrument.Timer;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.Pageable;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.List;
    import java.util.UUID;

    /**
     * Service class for managing meetings.
     * <p>
     * This service handles the scheduling of meetings by converting FREE slots into BUSY slots
     * using an atomic update to prevent double booking. It also provides functionality to list
     * meetings within a specific calendar and time range. Micrometer metrics are added for
     * observability.
     */
    @Service
    public class MeetingService {
        private final SlotRepository slotRepo;
        private final MeetingRepository meetingRepo;
        private final ParticipantRepository participantRepo;

        // Metrics
        private final Counter bookingSuccess;
        private final Counter bookingConflict;
        private final Timer scheduleTimer;

        /**
         * Constructs a new MeetingService with the required repositories and metrics registry.
         *
         * @param slotRepo        the repository for managing slots
         * @param meetingRepo     the repository for managing meetings
         * @param participantRepo the repository for managing participants
         * @param registry        the Micrometer metrics registry
         */
        public MeetingService(SlotRepository slotRepo, MeetingRepository meetingRepo,
                              ParticipantRepository participantRepo, MeterRegistry registry) {
            this.slotRepo = slotRepo;
            this.meetingRepo = meetingRepo;
            this.participantRepo = participantRepo;

            this.bookingSuccess = Counter.builder("doodle_meetings_scheduled_total")
                    .description("Total meetings successfully scheduled").register(registry);
            this.bookingConflict = Counter.builder("doodle_booking_conflicts_total")
                    .description("Total booking conflicts where slot was not free").register(registry);
            this.scheduleTimer = Timer.builder("doodle_schedule_timer")
                    .description("Time spent scheduling meetings").register(registry);
        }

        /**
         * Schedules a meeting on a FREE slot.
         * <p>
         * The operation is transactional and starts with an atomic FREE->BUSY update. If no rows
         * are updated, the slot was already taken or not free. Participants are also persisted
         * and attached to the meeting entity.
         *
         * @param slotId       the ID of the slot to schedule the meeting on
         * @param title        the title of the meeting
         * @param description  the description of the meeting
         * @param participants the list of participant email addresses
         * @return the scheduled Meeting entity
         * @throws BadRequestException if the slot is not free
         * @throws NotFoundException   if the slot is not found after the update
         */
        @Transactional
        public Meeting schedule(UUID slotId, String title, String description, List<String> participants) {
            return scheduleTimer.record(() -> {
                int updated = slotRepo.markBusyIfFree(slotId);
                if (updated == 0) {
                    bookingConflict.increment();
                    throw new BadRequestException("slot is not free");
                }
                Slot slot = slotRepo.findById(slotId).orElseThrow(() -> new NotFoundException("slot not found after update"));

                Meeting m = new Meeting();
                m.setSlot(slot);
                m.setTitle(title);
                m.setDescription(description);
                Meeting saved = meetingRepo.save(m);

                // Persist participants and also attach to entity to reflect in response
                for (String email : participants) {
                    Participant p = new Participant(saved, email);
                    participantRepo.save(p);
                    saved.getParticipants().add(p);
                }
                bookingSuccess.increment();
                return saved;
            });
        }

        /**
         * Lists meetings by calendar and time window.
         *
         * @param calendarId the ID of the calendar to list meetings for
         * @param from       the start of the time window
         * @param to         the end of the time window
         * @param pageable   the pagination information
         * @return a paginated list of meetings within the specified time window
         */
        public Page<Meeting> list(UUID calendarId, java.time.Instant from, java.time.Instant to, Pageable pageable) {
            return meetingRepo.findInRange(calendarId, from, to, pageable);
        }
    }