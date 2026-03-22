package com.example.supportticketapi.service;

import com.example.supportticketapi.config.SlaProperties;
import com.example.supportticketapi.enums.TicketPriority;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketSlaService {

    private final SlaProperties slaProperties;

    public LocalDateTime calculateDueAt(TicketPriority priority, LocalDateTime baseTime) {
        return switch (priority) {
            case LOW -> baseTime.plusHours(slaProperties.lowHours());
            case MEDIUM -> baseTime.plusHours(slaProperties.mediumHours());
            case HIGH -> baseTime.plusHours(slaProperties.highHours());
            case CRITICAL -> baseTime.plusHours(slaProperties.criticalHours());
        };
    }
}
