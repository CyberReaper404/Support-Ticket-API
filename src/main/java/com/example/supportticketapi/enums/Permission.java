package com.example.supportticketapi.enums;

import java.util.EnumSet;
import java.util.Set;

public enum Permission {
    AUTH_SELF_READ("auth:self:read"),
    TICKET_CREATE("ticket:create"),
    TICKET_READ_OWN("ticket:own:read"),
    TICKET_QUEUE_READ("ticket:queue:read"),
    TICKET_STATUS_UPDATE("ticket:status:update"),
    TICKET_PRIORITY_UPDATE("ticket:priority:update"),
    TICKET_ASSIGN("ticket:assign"),
    TICKET_COMMENT_PUBLIC("ticket:comment:public"),
    TICKET_COMMENT_INTERNAL("ticket:comment:internal"),
    TICKET_ATTACHMENT_PUBLIC("ticket:attachment:public"),
    TICKET_ATTACHMENT_INTERNAL("ticket:attachment:internal"),
    DASHBOARD_READ("dashboard:read"),
    USER_READ("user:read"),
    USER_MANAGE("user:manage");

    private final String authority;

    Permission(String authority) {
        this.authority = authority;
    }

    public String authority() {
        return authority;
    }

    public static Set<Permission> all() {
        return EnumSet.allOf(Permission.class);
    }
}
