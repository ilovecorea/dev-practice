-- 세션 A: 계좌 110-000001에서 100만 원을 빼고, 10초 동안 COMMIT 하지 않는다.
set feedback on
update account set balance = balance - 1000000 where account_no = '110-000001';
select balance from account where account_no = '110-000001';
exec dbms_session.sleep(10)
commit;
