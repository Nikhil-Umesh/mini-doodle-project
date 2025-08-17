package com.example.doodle.domain;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * User aggregate root.
 * Each user owns a single CalendarEntity created automatically.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "ux_users_email", columnList = "email", unique = true)
})
public class User {
    @Id @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToOne(mappedBy = "owner", cascade = CascadeType.ALL, optional = false)
    private CalendarEntity calendar;

    /** Convenience factory that also creates a calendar. */
    public static User of(String name, String email) {
        User u = new User();
        u.name = name; u.email = email;
        CalendarEntity cal = new CalendarEntity();
        cal.setOwner(u);
        u.calendar = cal;
        return u;
    }

    // Getters/setters
    public UUID getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public CalendarEntity getCalendar() { return calendar; }
    public void setCalendar(CalendarEntity calendar) { this.calendar = calendar; }
}
