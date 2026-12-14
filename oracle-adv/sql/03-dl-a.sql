-- 세션 A: 계좌 1에서 계좌 2로 이체한다(계좌 1을 먼저 잠근다).
set timing on
update account set balance = balance - 10000 where account_no = '110-000001';
exec dbms_session.sleep(3)
update account set balance = balance + 10000 where account_no = '110-000002';
exec dbms_session.sleep(5)
rollback;
