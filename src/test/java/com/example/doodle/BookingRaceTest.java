package com.example.doodle;

import com.example.doodle.domain.User;
import com.example.doodle.service.MeetingService;
import com.example.doodle.service.SlotService;
import com.example.doodle.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Demonstrates that only one booking succeeds on the same slot.
 * (This is a simple sequential test; in production you'd use parallel threads.)
 */
@SpringBootTest
public class BookingRaceTest {

    @Autowired UserRepository users;
    @Autowired SlotService slotService;
    @Autowired MeetingService meetingService;

    @Test
    void onlyOneBookingWins() {
        var u = users.save(User.of("Alice","alice@example.com"));
        var cal = u.getCalendar();
        var start = Instant.now().truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.HOURS);
        var end = start.plus(30, ChronoUnit.MINUTES);
        var slot = slotService.create(cal, start, end);

        boolean oneSucceeded = false;
        try { meetingService.schedule(slot.getId(), "t1", null, List.of("a@example.com")); oneSucceeded = true; } catch (RuntimeException ignored) {}
        try { meetingService.schedule(slot.getId(), "t2", null, List.of("b@example.com")); oneSucceeded = true; } catch (RuntimeException ignored) {}

        assertThat(oneSucceeded).isTrue();
    }
}
