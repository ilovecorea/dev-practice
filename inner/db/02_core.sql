-- 계정계 원장 테이블. core 사용자로 실행한다.
create table biz_day (
  id        number(1) default 1 primary key,
  biz_dt    char(8)   not null
);
insert into biz_day values (1, '20261217');

create table account (
  acct_no     varchar2(14)  primary key,
  cust_id     varchar2(10)  not null,
  cust_name   varchar2(50)  not null,
  rrn         varchar2(14)  not null,
  product_cd  varchar2(4)   not null,
  status      varchar2(10)  default 'ACTIVE' not null,
  balance     number(18)    default 0 not null,
  open_dt     char(8)       not null,
  upd_ts      timestamp(6)  default systimestamp not null
);

create sequence tx_seq start with 1 nocache;

create table tx_hist (
  tx_no          varchar2(20)  primary key,
  acct_no        varchar2(14)  not null references account,
  biz_dt         char(8)       not null,
  tx_type        varchar2(8)   not null,
  amount         number(18)    not null,
  balance_after  number(18)    not null,
  channel        varchar2(2)   not null,
  guid           varchar2(40)  not null,
  memo           varchar2(40),
  tx_ts          timestamp(6)  default systimestamp not null,
  upd_ts         timestamp(6)  default systimestamp not null
);
create index tx_hist_ix1 on tx_hist (acct_no, tx_ts);
create index tx_hist_ix2 on tx_hist (biz_dt);
create index tx_hist_ix3 on tx_hist (upd_ts);

-- 채널별 거래 통제 기준(4편)
create table channel_ctrl (
  channel       varchar2(2)   primary key,
  channel_name  varchar2(20)  not null,
  per_tx_limit  number(18)    not null,
  daily_limit   number(18)    not null,
  open_time     char(4)       not null,
  close_time    char(4)       not null,
  use_yn        char(1)       default 'Y' not null
);
insert into channel_ctrl values ('BR', '영업점',       1000000000, 5000000000, '0900', '1600', 'Y');
insert into channel_ctrl values ('IB', '인터넷뱅킹',     10000000,   50000000, '0000', '2400', 'Y');
insert into channel_ctrl values ('MB', '모바일뱅킹',      5000000,   10000000, '0000', '2400', 'Y');
insert into channel_ctrl values ('CC', '콜센터',          1000000,    3000000, '0900', '1800', 'Y');

-- 온라인 거래 상태(4편). CLOSING 이면 마감 작업 중이다.
create table online_status (
  id       number(1)    default 1 primary key,
  status   varchar2(10) not null,
  upd_ts   timestamp(6) default systimestamp not null
);
insert into online_status (id, status) values (1, 'OPEN');

commit;
