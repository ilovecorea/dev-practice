-- 세션 A: 계좌 110-000001에서 1만 원을 빼고 15초 동안 COMMIT 하지 않는다.
update account set balance = balance - 10000 where account_no = '110-000001';
exec dbms_session.sleep(15)
commit;
