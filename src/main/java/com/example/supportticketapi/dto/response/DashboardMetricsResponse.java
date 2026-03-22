package com.example.supportticketapi.dto.response;

import java.time.LocalDateTime;

public record DashboardMetricsResponse(
        long totalTickets,
        long openTickets,
        long inProgressTickets,
        long waitingCustomerTickets,
        long resolvedTickets,
        long closedTickets,
        long overdueTickets,
        long unassignedTickets,
        double averageResolutionHours,
        LocalDateTime generatedAt
) {
}
