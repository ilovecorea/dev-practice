-- FREEPDB1에 실습 계정 bank 와 고객, 계좌, 거래 테이블을 만든다.
alter session set container = FREEPDB1;
create user if not exists bank identified by "Bank_123" default tablespace users quota unlimited on users;
grant create session, create table, create sequence, create procedure to bank;
grant select on v_$mystat to bank;
grant select on v_$statname to bank;
grant select on v_$process to bank;
grant select on v_$session to bank;

create table if not exists bank.customer (
  customer_id   number generated always as identity,
  customer_name varchar2(50 char) not null,
  birth_date    date,
  created_at    timestamp default systimestamp not null,
  constraint customer_pk primary key (customer_id)
);
create table if not exists bank.account (
  account_no    varchar2(20 byte),
  customer_id   number not null,
  product_code  varchar2(10 byte) not null,
  balance       number(15) default 0 not null,
  interest_rate number(5,3) default 0 not null,
  status        varchar2(10 byte) default 'ACTIVE' not null,
  opened_on     date default trunc(sysdate) not null,
  closed_on     date,
  constraint account_pk primary key (account_no),
  constraint account_customer_fk foreign key (customer_id) references bank.customer (customer_id),
  constraint account_balance_ck check (balance >= 0),
  constraint account_status_ck check (status in ('ACTIVE', 'DORMANT', 'CLOSED'))
);
create table if not exists bank.txn (
  txn_id        number generated always as identity,
  account_no    varchar2(20 byte) not null,
  txn_type      varchar2(10 byte) not null,
  amount        number(15) not null,
  balance_after number(15) not null,
  txn_at        timestamp default systimestamp not null,
  memo          varchar2(100 char),
  constraint txn_pk primary key (txn_id),
  constraint txn_account_fk foreign key (account_no) references bank.account (account_no),
  constraint txn_type_ck check (txn_type in ('DEPOSIT', 'WITHDRAW')),
  constraint txn_amount_ck check (amount > 0)
);
