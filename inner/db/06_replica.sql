-- 조회 전용 DB 역할(5편). replica 사용자로 실행한다.
-- 원장을 복제한 구체화된 뷰를 만들고, 스케줄러 작업이 20초마다 새로 고친다. 새로 고치기 전까지는 원장과 다르다.
create materialized view account_mv
  build immediate refresh complete on demand
  as select acct_no, cust_id, cust_name, product_cd, status, balance from core.account;

create materialized view tx_hist_mv
  build immediate refresh complete on demand
  as select tx_no, acct_no, biz_dt, tx_type, amount, balance_after, channel, tx_ts from core.tx_hist;

create table refresh_log (
  refreshed_ts timestamp(6) not null
);
insert into refresh_log values (systimestamp);
commit;

begin
  dbms_scheduler.create_job(
    job_name        => 'REFRESH_REPLICA',
    job_type        => 'PLSQL_BLOCK',
    job_action      => 'begin dbms_mview.refresh(''ACCOUNT_MV,TX_HIST_MV'', ''CC''); update refresh_log set refreshed_ts = systimestamp; commit; end;',
    repeat_interval => 'FREQ=SECONDLY;INTERVAL=20',
    enabled         => true);
end;
/

grant select on account_mv to core;
grant select on tx_hist_mv to core;
grant select on refresh_log to core;
