package com.example.doodle.api;

        import com.example.doodle.model.FreeBusyResponse;
        import com.example.doodle.domain.Slot;
        import com.example.doodle.service.SlotService;
        import org.springframework.web.bind.annotation.*;

        import java.time.OffsetDateTime;
        import java.util.*;
        import java.util.stream.Collectors;

        /**
         * Controller for handling calendar-related operations.
         * Provides endpoints for retrieving free/busy information for a calendar.
         */
        @RestController
        public class CalendarController {
            private final SlotService slots;

            /**
             * Constructs a new CalendarController with the specified SlotService.
             *
             * @param slots the service used to manage and retrieve slot data
             */
            public CalendarController(SlotService slots) { this.slots = slots; }

            /**
             * Retrieves the free/busy information for a specific calendar within a given time range.
             * The response contains raw slots sorted by their start time.
             *
             * @param calendarId the unique identifier of the calendar
             * @param from the start of the time range to retrieve slots for
             * @param to the end of the time range to retrieve slots for
             * @return a FreeBusyResponse containing the list of time blocks with their statuses
             */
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