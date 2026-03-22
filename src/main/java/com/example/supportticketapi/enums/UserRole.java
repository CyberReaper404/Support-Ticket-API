package com.example.supportticketapi.enums;

import java.util.EnumSet;
import java.util.Set;

public enum UserRole {
    USER,
    TECHNICIAN,
    ADMIN;

    public Set<Permission> permissions() {
        return switch (this) {
            case USER -> EnumSet.of(
                    Permission.AUTH_SELF_READ,
                    Permission.TICKET_CREATE,
                    Permission.TICKET_READ_OWN,
                    Permission.TICKET_COMMENT_PUBLIC,
                    Permission.TICKET_ATTACHMENT_PUBLIC
            );
            case TECHNICIAN -> EnumSet.of(
                    Permission.AUTH_SELF_READ,
                    Permission.TICKET_CREATE,
                    Permission.TICKET_READ_OWN,
                    Permission.TICKET_QUEUE_READ,
                    Permission.TICKET_STATUS_UPDATE,
                    Permission.TICKET_PRIORITY_UPDATE,
                    Permission.TICKET_ASSIGN,
                    Permission.TICKET_COMMENT_PUBLIC,
                    Permission.TICKET_COMMENT_INTERNAL,
                    Permission.TICKET_ATTACHMENT_PUBLIC,
                    Permission.TICKET_ATTACHMENT_INTERNAL,
                    Permission.DASHBOARD_READ
            );
            case ADMIN -> EnumSet.copyOf(Permission.all());
        };
    }
}
