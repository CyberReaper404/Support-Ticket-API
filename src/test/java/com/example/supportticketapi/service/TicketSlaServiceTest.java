package com.example.supportticketapi.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.supportticketapi.config.SlaProperties;
import com.example.supportticketapi.enums.TicketPriority;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TicketSlaServiceTest {

    @Test
    void shouldCalculateDueAtForLowPriority() {
        TicketSlaService service = new TicketSlaService(new SlaProperties(48, 24, 8, 4));
        LocalDateTime baseTime = LocalDateTime.of(2026, 3, 22, 10, 0);

        assertThat(service.calculateDueAt(TicketPriority.LOW, baseTime)).isEqualTo(baseTime.plusHours(48));
    }

    @Test
    void shouldCalculateDueAtForMediumPriority() {
        TicketSlaService service = new TicketSlaService(new SlaProperties(48, 24, 8, 4));
        LocalDateTime baseTime = LocalDateTime.of(2026, 3, 22, 10, 0);

        assertThat(service.calculateDueAt(TicketPriority.MEDIUM, baseTime)).isEqualTo(baseTime.plusHours(24));
    }

    @Test
    void shouldCalculateDueAtForHighPriority() {
        TicketSlaService service = new TicketSlaService(new SlaProperties(48, 24, 8, 4));
        LocalDateTime baseTime = LocalDateTime.of(2026, 3, 22, 10, 0);

        assertThat(service.calculateDueAt(TicketPriority.HIGH, baseTime)).isEqualTo(baseTime.plusHours(8));
    }

    @Test
    void shouldCalculateDueAtForCriticalPriority() {
        TicketSlaService service = new TicketSlaService(new SlaProperties(48, 24, 8, 4));
        LocalDateTime baseTime = LocalDateTime.of(2026, 3, 22, 10, 0);

        assertThat(service.calculateDueAt(TicketPriority.CRITICAL, baseTime)).isEqualTo(baseTime.plusHours(4));
    }
}
