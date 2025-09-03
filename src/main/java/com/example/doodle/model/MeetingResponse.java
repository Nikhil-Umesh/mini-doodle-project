package com.example.doodle.model;

        import java.time.Instant;
        import java.util.List;
        import java.util.UUID;

        /**
         * Represents a meeting response returned to clients.
         * This record encapsulates the details of a meeting, including its unique identifiers,
         * time range, title, description, and the list of participants.
         *
         * @param id the unique identifier of the meeting
         * @param slotId the unique identifier of the slot associated with the meeting
         * @param calendarId the unique identifier of the calendar associated with the meeting
         * @param start the start timestamp of the meeting
         * @param end the end timestamp of the meeting
         * @param title the title of the meeting
         * @param description the description of the meeting
         * @param participants the list of participants in the meeting
         */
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