package com.example.supportticketapi.service;

import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.exception.BusinessException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class TicketWorkflowService {

    private final Map<TicketStatus, Set<TicketStatus>> transitions = buildTransitions();

    public List<TicketStatus> allowedTransitionsFrom(TicketStatus currentStatus) {
        return transitions.getOrDefault(currentStatus, EnumSet.noneOf(TicketStatus.class))
                .stream()
                .sorted()
                .toList();
    }

    public void assertTransitionAllowed(TicketStatus currentStatus, TicketStatus targetStatus) {
        if (!transitions.getOrDefault(currentStatus, EnumSet.noneOf(TicketStatus.class)).contains(targetStatus)) {
            throw new BusinessException(
                    "A transição de status de " + currentStatus + " para " + targetStatus + " não é permitida."
            );
        }
    }

    public Map<TicketStatus, List<TicketStatus>> describeWorkflow() {
        return transitions.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().sorted().toList(),
                        (left, right) -> left,
                        () -> new EnumMap<>(TicketStatus.class)
                ));
    }

    private Map<TicketStatus, Set<TicketStatus>> buildTransitions() {
        Map<TicketStatus, Set<TicketStatus>> map = new EnumMap<>(TicketStatus.class);
        map.put(TicketStatus.OPEN, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.WAITING_CUSTOMER, TicketStatus.CANCELLED));
        map.put(TicketStatus.IN_PROGRESS, EnumSet.of(TicketStatus.WAITING_CUSTOMER, TicketStatus.RESOLVED, TicketStatus.CANCELLED));
        map.put(TicketStatus.WAITING_CUSTOMER, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CANCELLED));
        map.put(TicketStatus.RESOLVED, EnumSet.of(TicketStatus.CLOSED, TicketStatus.IN_PROGRESS));
        map.put(TicketStatus.CLOSED, EnumSet.noneOf(TicketStatus.class));
        map.put(TicketStatus.CANCELLED, EnumSet.noneOf(TicketStatus.class));
        return map;
    }
}
