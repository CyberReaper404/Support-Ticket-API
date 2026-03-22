package com.example.supportticketapi.service;

import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.entity.TicketHistory;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketHistoryType;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.repository.TicketHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {

    private final TicketHistoryRepository ticketHistoryRepository;

    public TicketHistory createAndSave(
            Ticket ticket,
            String action,
            TicketHistoryType type,
            HistoryVisibility visibility,
            String message,
            String authorName,
            UserRole authorRole
    ) {
        TicketHistory history = TicketHistory.builder()
                .ticket(ticket)
                .action(action)
                .type(type)
                .visibility(visibility)
                .message(message)
                .authorName(authorName)
                .authorRole(authorRole)
                .build();

        ticket.addHistory(history);
        return ticketHistoryRepository.save(history);
    }
}
