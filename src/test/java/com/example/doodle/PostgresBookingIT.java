package com.example.doodle;

import com.example.doodle.domain.User;
import com.example.doodle.repo.UserRepository;
import com.example.doodle.service.MeetingService;
import com.example.doodle.service.SlotService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
public class PostgresBookingIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("spring.jpa.properties.hibernate.jdbc.time_zone", () -> "UTC");
    }

    @Autowired UserRepository users;
    @Autowired SlotService slotService;
    @Autowired MeetingService meetingService;

    @BeforeEach
    void clean() {
        // Let Spring/JPA manage lifecycle; DB is new each container start.
    }

    @Test
    void onlyOneBookingWinsUnderPostgresConcurrent() throws Exception {
        var u = users.save(User.of("PGUser","pguser@example.com"));
        var cal = u.getCalendar();
        var start = Instant.now().truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.HOURS);
        var end = start.plus(30, ChronoUnit.MINUTES);
        var slot = slotService.create(cal, start, end);

        var latch = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        List<Future<Boolean>> results = new ArrayList<>();

        for (int i=0;i<2;i++) {
            final int idx = i;
            results.add(pool.submit(() -> {
                latch.await();
                try {
                    meetingService.schedule(slot.getId(), "t"+idx, null, List.of("a"+idx+"@x.com"));
                    return true;
                } catch (RuntimeException ex) {
                    return false;
                }
            }));
        }
        latch.countDown();
        int successes = 0;
        for (var f : results) if (f.get()) successes++;
        pool.shutdown();

        assertThat(successes).isEqualTo(1);
    }
}
