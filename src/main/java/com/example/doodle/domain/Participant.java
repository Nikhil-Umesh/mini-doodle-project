package com.example.doodle.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** A meeting participant identified by email. */
@Entity
@Table(name = "participants", indexes = {
        @Index(name = "ix_participant_email", columnList = "email")
})
public class Participant {
    @Id @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    @Column(nullable = false)
    private String email;

    public Participant() {}
    public Participant(Meeting meeting, String email) { this.meeting = meeting; this.email = email; }

    public UUID getId() { return id; }
    public Meeting getMeeting() { return meeting; }
    public void setMeeting(Meeting meeting) { this.meeting = meeting; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
