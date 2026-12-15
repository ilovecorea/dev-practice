create table account (
    id         bigserial primary key,
    owner_name varchar(50) not null,
    balance    bigint      not null default 0
);
