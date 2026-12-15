alter table account add column status varchar(10) not null default 'ACTIVE';
create index idx_account_owner on account (owner_name);
