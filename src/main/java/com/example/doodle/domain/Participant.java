package com.example.doodle.domain;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Represents a meeting participant identified by their email address.
 * This entity is mapped to the `participants` table in the database.
 */
@Entity
@Table(name = "participants", indexes = {
        @Index(name = "ix_participant_email", columnList = "email")
})
public class Participant {

    /**
     * The unique identifier for the participant.
     * This is a primary key and is auto-generated.
     */
    @Id
    @GeneratedValue
    private UUID id;

    /**
     * The meeting that the participant is associated with.
     * This is a required field and is mapped to the `meeting_id` column.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    /**
     * The email address of the participant.
     * This is a required field and cannot be null.
     */
    @Column(nullable = false)
    private String email;

    /**
     * Default constructor for JPA.
     */
    public Participant() {}

    /**
     * Constructs a new Participant with the specified meeting and email.
     *
     * @param meeting the meeting the participant is associated with
     * @param email the email address of the participant
     */
    public Participant(Meeting meeting, String email) {
        this.meeting = meeting;
        this.email = email;
    }

    /**
     * Gets the unique identifier of the participant.
     *
     * @return the unique identifier of the participant
     */
    public UUID getId() {
        return id;
    }

    /**
     * Gets the meeting associated with the participant.
     *
     * @return the meeting associated with the participant
     */
    public Meeting getMeeting() {
        return meeting;
    }

    /**
     * Sets the meeting associated with the participant.
     *
     * @param meeting the meeting to associate with the participant
     */
    public void setMeeting(Meeting meeting) {
        this.meeting = meeting;
    }

    /**
     * Gets the email address of the participant.
     *
     * @return the email address of the participant
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address of the participant.
     *
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
}