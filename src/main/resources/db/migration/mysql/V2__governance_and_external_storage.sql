alter table app_users add column last_login_at datetime(6) null;

alter table ticket_attachments add column storage_provider varchar(30) not null default 'FILESYSTEM';
alter table ticket_attachments add column storage_bucket varchar(160) null;
