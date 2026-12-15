create table if not exists purchase_order (
    id         bigserial primary key,
    product_id bigint not null,
    qty        int    not null,
    amount     bigint not null
);
create table if not exists stock (
    product_id bigint primary key,
    qty        int    not null check (qty >= 0)
);
insert into stock (product_id, qty) values (1, 10) on conflict do nothing;
