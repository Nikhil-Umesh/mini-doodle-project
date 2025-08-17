package com.example.doodle.repo;

import com.example.doodle.domain.Slot;
import com.example.doodle.domain.SlotStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

/**
 * Slot repository with range queries and atomic state transition.
 */
public interface SlotRepository extends JpaRepository<Slot, UUID> {

    /** Returns true if any slot overlaps the given window in the same calendar. */
    @Query("select (count(s) > 0) from Slot s where s.calendar.id = :calendarId and s.start < :end and s.end > :start")
    boolean existsOverlap(@Param("calendarId") UUID calendarId,
                          @Param("start") Instant start,
                          @Param("end") Instant end);

    /** Same as existsOverlap but excludes the provided slot id (for updates). */
    @Query("select (count(s) > 0) from Slot s where s.calendar.id = :calendarId and s.id <> :slotId and s.start < :end and s.end > :start")
    boolean existsOverlapExcluding(@Param("calendarId") UUID calendarId,
                                   @Param("slotId") UUID slotId,
                                   @Param("start") Instant start,
                                   @Param("end") Instant end);

    /** List slots that intersect the [from,to) window, optionally filtered by status. */
    @Query("select s from Slot s where s.calendar.id = :calendarId and s.start < :to and s.end > :from and (:status is null or s.status = :status)")
    Page<Slot> findInRange(@Param("calendarId") UUID calendarId,
                           @Param("from") Instant from,
                           @Param("to") Instant to,
                           @Param("status") SlotStatus status,
                           Pageable pageable);

    /**
     * Atomic state transition FREE->BUSY to prevent double booking.
     * Returns number of rows changed (0 if already BUSY or not found).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Slot s set s.status = 'BUSY' where s.id = :id and s.status = 'FREE'")
    int markBusyIfFree(@Param("id") UUID id);
}
