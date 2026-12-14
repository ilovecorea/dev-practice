-- 언두에 남은 이전 값으로, 1분 전 시점의 잔액을 조회한다.
set linesize 200 feedback off
select balance now_balance from account where account_no = '110-000001';
select balance before_1min from account as of timestamp (systimestamp - interval '1' minute)
 where account_no = '110-000001';
