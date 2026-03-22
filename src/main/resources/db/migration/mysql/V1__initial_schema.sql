create table app_users (
    id bigint not null auto_increment primary key,
    full_name varchar(120) not null,
    email varchar(160) not null,
    password_hash varchar(255) not null,
    role varchar(20) not null,
    active boolean not null default true,
    created_at datetime(6) not null,
    updated_at datetime(6) not null
);

create unique index ux_app_users_email on app_users(email);

create table tickets (
    id bigint not null auto_increment primary key,
    reference_code varchar(30) not null,
    title varchar(150) not null,
    description varchar(4000) not null,
    requester_id bigint not null,
    assignee_id bigint null,
    status varchar(30) not null,
    priority varchar(20) not null,
    category varchar(40) not null,
    sla_due_at datetime(6) not null,
    resolved_at datetime(6) null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint fk_tickets_requester foreign key (requester_id) references app_users(id),
    constraint fk_tickets_assignee foreign key (assignee_id) references app_users(id)
);

create unique index ux_tickets_reference_code on tickets(reference_code);
create index ix_tickets_status on tickets(status);
create index ix_tickets_priority on tickets(priority);
create index ix_tickets_category on tickets(category);
create index ix_tickets_assignee_id on tickets(assignee_id);
create index ix_tickets_requester_id on tickets(requester_id);
create index ix_tickets_created_at on tickets(created_at);

create table ticket_histories (
    id bigint not null auto_increment primary key,
    ticket_id bigint not null,
    action varchar(80) not null,
    type varchar(20) not null,
    visibility varchar(20) not null,
    message varchar(2000) not null,
    author_name varchar(120) not null,
    author_role varchar(20) null,
    created_at datetime(6) not null,
    constraint fk_ticket_histories_ticket foreign key (ticket_id) references tickets(id)
);

create index ix_ticket_histories_ticket_id on ticket_histories(ticket_id);
create index ix_ticket_histories_created_at on ticket_histories(created_at);

create table ticket_attachments (
    id bigint not null auto_increment primary key,
    ticket_id bigint not null,
    original_file_name varchar(255) not null,
    stored_file_name varchar(255) not null,
    content_type varchar(120) null,
    size_bytes bigint not null,
    visibility varchar(20) not null,
    uploaded_by_name varchar(120) not null,
    uploaded_by_role varchar(20) null,
    storage_path varchar(500) not null,
    created_at datetime(6) not null,
    constraint fk_ticket_attachments_ticket foreign key (ticket_id) references tickets(id)
);

create index ix_ticket_attachments_ticket_id on ticket_attachments(ticket_id);
