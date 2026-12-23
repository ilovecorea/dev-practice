-- 실습 데이터를 처음 상태로 되돌린다. sysdba 로 실행한다.
alter session set container = ORCLPDB1;
delete from info.dw_tx;
delete from info.dw_account;
delete from info.load_log;
-- 적재 이력 번호가 다시 1번부터 매겨지게 한다.
alter table info.load_log modify run_id generated always as identity (start with 1);
delete from info.cdc_mark;
delete from info.recon_result;
delete from core.tx_hist where guid not like 'SEED-%';
delete from core.account where acct_no not like '110000000000%';
-- 거래 번호가 다시 121번부터 매겨지게 한다.
alter sequence core.tx_seq restart start with 121;
update core.account set balance = case acct_no
  when '11000000000001' then 3000000 when '11000000000002' then 1500000
  when '11000000000003' then 50000000 when '11000000000004' then 700000 else 0 end,
  status = case acct_no when '11000000000004' then 'SUSPENDED' when '11000000000005' then 'CLOSED' else 'ACTIVE' end,
  upd_ts = systimestamp;
update core.online_status set status = 'OPEN', upd_ts = systimestamp;
update core.channel_ctrl set open_time = case channel when 'BR' then '0900' when 'CC' then '0900' else '0000' end, use_yn = 'Y';
commit;
