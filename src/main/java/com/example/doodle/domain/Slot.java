package com.example.doodle.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * A time Slot in a user's calendar.
 * <ul>
 *   <li>Non-overlapping within a calendar.</li>
 *   <li>Marked FREE by default, transitions to BUSY when booked.</li>
 * </ul>
 */
@Entity
@Table(name = "slots", indexes = {
        @Index(name = "ix_slot_calendar_start", columnList = "calendar_id,start_time"),
        @Index(name = "ix_slot_calendar_end", columnList = "calendar_id,end_time")
})
public class Slot {
    @Id @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private CalendarEntity calendar;

    @Column(name = "start_time", nullable = false)
    private Instant start;

    @Column(name = "end_time", nullable = false)
    private Instant end;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.FREE;

    /** Optimistic lock to prevent lost updates on edits. */
    @Version
    private long version;

    // Getters/setters
    public UUID getId() { return id; }
    public CalendarEntity getCalendar() { return calendar; }
    public void setCalendar(CalendarEntity calendar) { this.calendar = calendar; }
    public Instant getStart() { return start; }
    public void setStart(Instant start) { this.start = start; }
    public Instant getEnd() { return end; }
    public void setEnd(Instant end) { this.end = end; }
    public SlotStatus getStatus() { return status; }
    public void setStatus(SlotStatus status) { this.status = status; }
}
