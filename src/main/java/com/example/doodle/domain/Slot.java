package com.example.doodle.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a time Slot in a user's calendar.
 * <ul>
 *   <li>Slots are non-overlapping within a calendar.</li>
 *   <li>Each slot is marked as FREE by default and transitions to BUSY when booked.</li>
 * </ul>
 */
@Entity
@Table(name = "slots", indexes = {
        @Index(name = "ix_slot_calendar_start", columnList = "calendar_id,start_time"),
        @Index(name = "ix_slot_calendar_end", columnList = "calendar_id,end_time")
})
public class Slot {

    /**
     * The unique identifier for the slot.
     * This is a primary key and is auto-generated.
     */
    @Id
    @GeneratedValue
    private UUID id;

    /**
     * The calendar to which this slot belongs.
     * This is a required field and is mapped to the `calendar_id` column.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private CalendarEntity calendar;

    /**
     * The start time of the slot.
     * This is a required field and is mapped to the `start_time` column.
     */
    @Column(name = "start_time", nullable = false)
    private Instant start;

    /**
     * The end time of the slot.
     * This is a required field and is mapped to the `end_time` column.
     */
    @Column(name = "end_time", nullable = false)
    private Instant end;

    /**
     * The status of the slot, indicating whether it is FREE or BUSY.
     * This is a required field and is stored as a string in the database.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.FREE;

    /**
     * The version number used for optimistic locking to prevent lost updates during edits.
     */
    @Version
    private long version;

    /**
     * Gets the unique identifier of the slot.
     *
     * @return the unique identifier of the slot
     */
    public UUID getId() {
        return id;
    }

    /**
     * Gets the calendar associated with the slot.
     *
     * @return the calendar associated with the slot
     */
    public CalendarEntity getCalendar() {
        return calendar;
    }

    /**
     * Sets the calendar associated with the slot.
     *
     * @param calendar the calendar to associate with the slot
     */
    public void setCalendar(CalendarEntity calendar) {
        this.calendar = calendar;
    }

    /**
     * Gets the start time of the slot.
     *
     * @return the start time of the slot
     */
    public Instant getStart() {
        return start;
    }

    /**
     * Sets the start time of the slot.
     *
     * @param start the start time to set
     */
    public void setStart(Instant start) {
        this.start = start;
    }

    /**
     * Gets the end time of the slot.
     *
     * @return the end time of the slot
     */
    public Instant getEnd() {
        return end;
    }

    /**
     * Sets the end time of the slot.
     *
     * @param end the end time to set
     */
    public void setEnd(Instant end) {
        this.end = end;
    }

    /**
     * Gets the status of the slot.
     *
     * @return the status of the slot
     */
    public SlotStatus getStatus() {
        return status;
    }

    /**
     * Sets the status of the slot.
     *
     * @param status the status to set
     */
    public void setStatus(SlotStatus status) {
        this.status = status;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}