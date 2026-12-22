-- 26ai 전용. 세션 B: 같은 행에서 3만 원을 빼고, 이어서 2만 원을 더 뺀다. COMMIT 한 뒤 잔액을 다시 조회한다.
set timing on feedback on
update resv_demo set balance = balance - 30000 where id = 1;
update resv_demo set balance = balance - 20000 where id = 1;
select balance from resv_demo where id = 1;
commit;
select balance from resv_demo where id = 1;
