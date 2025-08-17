package com.example.doodle.repo;

import com.example.doodle.domain.CalendarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

/** Repository for calendars. */
public interface CalendarRepository extends JpaRepository<CalendarEntity, UUID> {}
