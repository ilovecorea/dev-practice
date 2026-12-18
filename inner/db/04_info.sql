-- 정보계 테이블. info 사용자로 실행한다.
create table dw_account (
  base_dt          char(8)       not null,
  acct_no          varchar2(14)  not null,
  cust_id          varchar2(10)  not null,
  cust_name        varchar2(50)  not null,
  product_cd       varchar2(4)   not null,
  status           varchar2(10)  not null,
  balance          number(18)    not null,
  load_ts          timestamp(6)  default systimestamp not null,
  constraint dw_account_pk primary key (base_dt, acct_no)
);

create table dw_tx (
  tx_no          varchar2(20)  primary key,
  acct_no        varchar2(14)  not null,
  biz_dt         char(8)       not null,
  tx_type        varchar2(8)   not null,
  amount         number(18)    not null,
  channel        varchar2(2)   not null,
  tx_ts          timestamp(6)  not null,
  load_ts        timestamp(6)  default systimestamp not null
);
create index dw_tx_ix1 on dw_tx (biz_dt);

-- 적재 작업마다 한 줄씩 남기는 기록(6~9편)
create table load_log (
  run_id       number        generated always as identity primary key,
  job_name     varchar2(30)  not null,
  base_dt      char(8),
  rows_read    number,
  rows_loaded  number,
  mark_from    varchar2(40),
  mark_to      varchar2(40),
  started_ts   timestamp(6)  not null,
  finished_ts  timestamp(6),
  status       varchar2(10)  not null,
  message      varchar2(200)
);

-- 변경분 추출이 어디까지 읽었는지 적어 두는 표(7편)
create table cdc_mark (
  job_name   varchar2(30)  primary key,
  mark       varchar2(40)  not null,
  upd_ts     timestamp(6)  default systimestamp not null
);

-- 대조 결과(8편)
create table recon_result (
  base_dt      char(8)       not null,
  item         varchar2(30)  not null,
  core_value   number        not null,
  info_value   number        not null,
  diff         number        not null,
  result       varchar2(4)   not null,
  checked_ts   timestamp(6)  default systimestamp not null
);
