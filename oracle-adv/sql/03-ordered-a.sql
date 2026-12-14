-- 세션 A: 계좌 1에서 계좌 2로 이체한다. 계좌 번호가 작은 계좌부터 하나씩 먼저 잠근다.
set timing on
select balance from account where account_no = '110-000001' for update;
select balance from account where account_no = '110-000002' for update;
exec dbms_session.sleep(3)
update account set balance = balance - 10000 where account_no = '110-000001';
update account set balance = balance + 10000 where account_no = '110-000002';
commit;
