-- 26ai 전용. 세션 A(낮은 우선순위): 계좌 110-000001을 바꾸고 20초 동안 COMMIT 하지 않는다.
set feedback on
alter session set txn_priority = LOW;
update account set balance = balance - 10000 where account_no = '110-000001';
exec dbms_session.sleep(20)
commit;
select balance from account where account_no = '110-000001';
