package com.example.doodle.service;

import com.example.doodle.domain.CalendarEntity;
import com.example.doodle.repo.CalendarRepository;
import com.example.doodle.support.Exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import java.util.UUID;

/**
 * Service class for managing calendar-related operations.
 * This class provides methods to interact with the calendar repository
 * and handle business logic related to calendars.
 */
@Service
public class CalendarService {

    private final CalendarRepository repo;

    /**
     * Constructs a new instance of CalendarService.
     *
     * @param repo the CalendarRepository used to interact with the database
     */
    public CalendarService(CalendarRepository repo) {
        this.repo = repo;
    }

    /**
     * Retrieves a calendar entity by its unique identifier.
     * If the calendar is not found, a NotFoundException is thrown.
     *
     * @param id the UUID of the calendar to retrieve
     * @return the CalendarEntity corresponding to the given ID
     * @throws NotFoundException if no calendar is found with the given ID
     */
    public CalendarEntity get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Calendar not found"));
    }
}