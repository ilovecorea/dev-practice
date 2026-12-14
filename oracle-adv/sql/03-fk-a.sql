-- 세션 A: 계좌 110-000001에 입금 거래를 기록하고, 15초 동안 COMMIT 하지 않는다.
insert into txn (account_no, txn_type, amount, balance_after, txn_at, memo)
values ('110-000001', 'DEPOSIT', 10000, 2690000, systimestamp, '잠금 실습');
exec dbms_session.sleep(15)
rollback;
