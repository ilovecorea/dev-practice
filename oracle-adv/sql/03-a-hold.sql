-- 세션 A: 계좌 110-000001을 SELECT FOR UPDATE 로 잠그고 10초 동안 COMMIT 하지 않는다.
select account_no, balance from account where account_no = '110-000001' for update;
exec dbms_session.sleep(10)
commit;
