package com.example.doodle.service;

import com.example.doodle.domain.CalendarEntity;
import com.example.doodle.repo.CalendarRepository;
import com.example.doodle.support.Exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CalendarServiceTest {

    private CalendarRepository repo;
    private CalendarService service;

    @BeforeEach
    void setUp() {
        repo = Mockito.mock(CalendarRepository.class);
        service = new CalendarService(repo);
    }

    @Test
    void retrievesCalendarByIdWhenExists() {
        UUID id = UUID.randomUUID();
        CalendarEntity calendar = new CalendarEntity();
        calendar.setId(id);
        when(repo.findById(id)).thenReturn(Optional.of(calendar));

        CalendarEntity result = service.get(id);

        assertEquals(calendar, result);
        verify(repo, times(1)).findById(id);
    }

    @Test
    void throwsNotFoundExceptionWhenCalendarDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.get(id));
        verify(repo, times(1)).findById(id);
    }
}