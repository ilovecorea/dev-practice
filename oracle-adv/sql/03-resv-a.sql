-- 26ai 전용. 세션 A: reservable 열에서 6만 원을 빼고 10초 동안 COMMIT 하지 않는다. COMMIT 한 뒤 잔액을 다시 조회한다.
set timing on feedback on
update resv_demo set balance = balance - 60000 where id = 1;
select balance from resv_demo where id = 1;
exec dbms_session.sleep(10)
commit;
select balance from resv_demo where id = 1;
