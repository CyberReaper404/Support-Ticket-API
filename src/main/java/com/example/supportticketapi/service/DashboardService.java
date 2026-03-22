package com.example.supportticketapi.service;

import com.example.supportticketapi.dto.response.DashboardMetricsResponse;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.observability.TicketMetricsService;
import com.example.supportticketapi.repository.TicketRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final TicketMetricsService ticketMetricsService;

    @Transactional(readOnly = true)
    public DashboardMetricsResponse getMetrics() {
        long started = System.nanoTime();
        List<Ticket> tickets = ticketRepository.findAll();
        long totalTickets = tickets.size();
        long openTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.OPEN).count();
        long inProgressTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.IN_PROGRESS).count();
        long waitingCustomerTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.WAITING_CUSTOMER).count();
        long resolvedTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.RESOLVED).count();
        long closedTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.CLOSED).count();
        long overdueTickets = tickets.stream()
                .filter(ticket -> ticket.getResolvedAt() == null && ticket.getSlaDueAt().isBefore(LocalDateTime.now()))
                .count();
        long unassignedTickets = tickets.stream().filter(ticket -> ticket.getAssignee() == null).count();

        double averageResolutionHours = tickets.stream()
                .filter(ticket -> ticket.getResolvedAt() != null)
                .mapToLong(ticket -> Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()).toHours())
                .average()
                .orElse(0);

        DashboardMetricsResponse response = new DashboardMetricsResponse(
                totalTickets,
                openTickets,
                inProgressTickets,
                waitingCustomerTickets,
                resolvedTickets,
                closedTickets,
                overdueTickets,
                unassignedTickets,
                averageResolutionHours,
                LocalDateTime.now()
        );
        ticketMetricsService.recordDashboardAccess();
        ticketMetricsService.recordOperationDuration("dashboard.metrics", System.nanoTime() - started);
        return response;
    }
}
