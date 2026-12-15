create table if not exists settlement (
    order_id    varchar(20) primary key,
    customer_id varchar(20) not null,
    amount      bigint      not null,
    fee         bigint      not null,
    settle_date date        not null
);
