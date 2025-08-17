package com.example.doodle.repo;

import com.example.doodle.domain.Meeting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.UUID;

/** Repository for meetings with range query by calendar. */
public interface MeetingRepository extends JpaRepository<Meeting, UUID> {
    @Query("select m from Meeting m where m.slot.calendar.id = :calendarId and m.slot.start < :to and m.slot.end > :from")
    Page<Meeting> findInRange(@Param("calendarId") UUID calendarId,
                               @Param("from") Instant from,
                               @Param("to") Instant to,
                               Pageable pageable);
}
