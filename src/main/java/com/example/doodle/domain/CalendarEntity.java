package com.example.doodle.domain;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Calendar entity. It's intentionally thin: ownership + identity.
 * It owns Slots which represent the user's availability.
 */
@Entity
@Table(name = "calendars")
public class CalendarEntity {
    @Id @GeneratedValue
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "owner_id", nullable = false, unique = true)
    private User owner;

    public UUID getId() { return id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}
