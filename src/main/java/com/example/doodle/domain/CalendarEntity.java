package com.example.doodle.domain;

 import jakarta.persistence.*;
 import java.util.UUID;

 /**
  * Represents a calendar entity in the system.
  * A calendar is associated with a specific user and contains slots that represent the user's availability.
  */
 @Entity
 @Table(name = "calendars")
 public class CalendarEntity {
     /**
      * The unique identifier of the calendar.
      */
     @Id @GeneratedValue
     private UUID id;

     /**
      * The owner of the calendar. This is a one-to-one relationship with the User entity.
      */
     @OneToOne(optional = false)
     @JoinColumn(name = "owner_id", nullable = false, unique = true)
     private User owner;

     /**
      * Retrieves the unique identifier of the calendar.
      *
      * @return the unique identifier of the calendar
      */
     public UUID getId() { return id; }

     /**
      * Retrieves the owner of the calendar.
      *
      * @return the user who owns the calendar
      */
     public User getOwner() { return owner; }

     /**
      * Sets the owner of the calendar.
      *
      * @param owner the user to be set as the owner of the calendar
      */
     public void setOwner(User owner) { this.owner = owner; }

     public void setId(UUID id) { this.id = id; }
 }