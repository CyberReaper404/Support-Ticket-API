package com.example.supportticketapi.observability;

import com.example.supportticketapi.enums.AttachmentStorageProvider;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketMetricsService {

    private final MeterRegistry meterRegistry;

    public void recordTicketCreated(TicketCategory category) {
        meterRegistry.counter("support.ticket.created", "category", category.name()).increment();
    }

    public void recordStatusTransition(TicketStatus from, TicketStatus to) {
        meterRegistry.counter(
                "support.ticket.status.transition",
                "from", from.name(),
                "to", to.name()
        ).increment();
    }

    public void recordPriorityUpdated(TicketPriority from, TicketPriority to) {
        meterRegistry.counter(
                "support.ticket.priority.updated",
                "from", from.name(),
                "to", to.name()
        ).increment();
    }

    public void recordAssigneeUpdated() {
        meterRegistry.counter("support.ticket.assignee.updated").increment();
    }

    public void recordCommentAdded(HistoryVisibility visibility) {
        meterRegistry.counter("support.ticket.comment.added", "visibility", visibility.name()).increment();
    }

    public void recordAttachmentUploaded(HistoryVisibility visibility, AttachmentStorageProvider provider) {
        meterRegistry.counter(
                "support.ticket.attachment.uploaded",
                "visibility", visibility.name(),
                "provider", provider.name()
        ).increment();
    }

    public void recordTicketListAccess(String audience) {
        meterRegistry.counter("support.ticket.list.access", "audience", audience).increment();
    }

    public void recordDashboardAccess() {
        meterRegistry.counter("support.dashboard.read").increment();
    }

    public void recordOperationDuration(String operation, long durationNanos) {
        Timer.builder("support.operation.duration")
                .tag("operation", operation)
                .register(meterRegistry)
                .record(durationNanos, TimeUnit.NANOSECONDS);
    }
}
