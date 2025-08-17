package com.example.doodle.service;

import com.example.doodle.domain.CalendarEntity;
import com.example.doodle.repo.CalendarRepository;
import com.example.doodle.support.Exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import java.util.UUID;

/** Service for fetching calendars (thin). */
@Service
public class CalendarService {
    private final CalendarRepository repo;
    public CalendarService(CalendarRepository repo) { this.repo = repo; }

    /** Load a calendar or throw 404. */
    public CalendarEntity get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Calendar not found"));
    }
}
