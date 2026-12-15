create table transfer (
    id         bigserial primary key,
    from_id    bigint not null references account (id),
    to_id      bigint not null references account (id),
    amount     bigint not null
);
alter table account add constraint chk_balance check (balance >= 0);
