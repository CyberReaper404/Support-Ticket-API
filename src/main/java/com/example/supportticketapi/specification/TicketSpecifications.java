package com.example.supportticketapi.specification;

import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class TicketSpecifications {

    private TicketSpecifications() {
    }

    public static Specification<Ticket> statusEquals(TicketStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Ticket> priorityEquals(TicketPriority priority) {
        return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    public static Specification<Ticket> categoryEquals(TicketCategory category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("category"), category);
    }

    public static Specification<Ticket> assigneeEmailEquals(String assigneeEmail) {
        return (root, query, cb) -> !StringUtils.hasText(assigneeEmail)
                ? null
                : cb.equal(cb.lower(root.join("assignee").get("email")), assigneeEmail.trim().toLowerCase());
    }

    public static Specification<Ticket> requesterIdEquals(Long requesterId) {
        return (root, query, cb) -> requesterId == null ? null : cb.equal(root.join("requester").get("id"), requesterId);
    }

    public static Specification<Ticket> createdAtBetween(LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            if (from == null && to == null) {
                return null;
            }

            LocalDateTime start = from != null ? from.atStartOfDay() : LocalDate.of(1970, 1, 1).atStartOfDay();
            LocalDateTime end = to != null
                    ? to.plusDays(1).atStartOfDay().minusNanos(1)
                    : LocalDateTime.now().plusYears(50);
            return cb.between(root.get("createdAt"), start, end);
        };
    }

    public static Specification<Ticket> overdue(Boolean overdue) {
        return (root, query, cb) -> {
            if (overdue == null) {
                return null;
            }

            if (overdue) {
                return cb.and(
                        cb.isNull(root.get("resolvedAt")),
                        cb.lessThan(root.get("slaDueAt"), LocalDateTime.now())
                );
            }

            return cb.or(
                    cb.isNotNull(root.get("resolvedAt")),
                    cb.greaterThanOrEqualTo(root.get("slaDueAt"), LocalDateTime.now())
            );
        };
    }

    public static Specification<Ticket> search(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return null;
            }

            String like = "%" + search.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("referenceCode")), like),
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };
    }
}
