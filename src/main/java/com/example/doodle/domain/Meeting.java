package com.example.doodle.domain;

    import jakarta.persistence.*;
    import java.util.*;

    /**
     * Represents a meeting entity in the system.
     * A meeting overlays exactly one BUSY slot (1:1 relationship) and contains details such as title, description, and participants.
     * Participants are stored as simple email addresses for simplicity.
     */
    @Entity
    @Table(name = "meetings")
    public class Meeting {
        /**
         * The unique identifier of the meeting.
         */
        @Id @GeneratedValue
        private UUID id;

        /**
         * The slot associated with the meeting. This is a one-to-one relationship.
         * The slot represents the time block during which the meeting occurs.
         */
        @OneToOne(optional = false)
        @JoinColumn(name = "slot_id", nullable = false, unique = true)
        private Slot slot;

        /**
         * The title of the meeting.
         */
        @Column(nullable = false)
        private String title;

        /**
         * A detailed description of the meeting.
         * The description can have a maximum length of 4000 characters.
         */
        @Column(length = 4000)
        private String description;

        /**
         * The list of participants in the meeting.
         * Each participant is represented by their email address.
         * This is a one-to-many relationship with the Participant entity.
         * Cascade and orphan removal are enabled to manage participants' lifecycle.
         */
        @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<Participant> participants = new ArrayList<>();

        /**
         * Retrieves the unique identifier of the meeting.
         *
         * @return the unique identifier of the meeting
         */
        public UUID getId() { return id; }

        /**
         * Retrieves the slot associated with the meeting.
         *
         * @return the slot associated with the meeting
         */
        public Slot getSlot() { return slot; }

        /**
         * Sets the slot associated with the meeting.
         *
         * @param slot the slot to be associated with the meeting
         */
        public void setSlot(Slot slot) { this.slot = slot; }

        /**
         * Retrieves the title of the meeting.
         *
         * @return the title of the meeting
         */
        public String getTitle() { return title; }

        /**
         * Sets the title of the meeting.
         *
         * @param title the title to be set for the meeting
         */
        public void setTitle(String title) { this.title = title; }

        /**
         * Retrieves the description of the meeting.
         *
         * @return the description of the meeting
         */
        public String getDescription() { return description; }

        /**
         * Sets the description of the meeting.
         *
         * @param description the description to be set for the meeting
         */
        public void setDescription(String description) { this.description = description; }

        /**
         * Retrieves the list of participants in the meeting.
         *
         * @return the list of participants in the meeting
         */
        public List<Participant> getParticipants() { return participants; }
    }