package com.example.doodle.domain;

import jakarta.persistence.*;
import java.util.*;

/**
 * Meeting overlays exactly one BUSY Slot (1:1).
 * Participants are stored as simple emails for simplicity.
 */
@Entity
@Table(name = "meetings")
public class Meeting {
    @Id @GeneratedValue
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "slot_id", nullable = false, unique = true)
    private Slot slot;

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String description;

    @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Participant> participants = new ArrayList<>();

    public UUID getId() { return id; }
    public Slot getSlot() { return slot; }
    public void setSlot(Slot slot) { this.slot = slot; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Participant> getParticipants() { return participants; }
}
