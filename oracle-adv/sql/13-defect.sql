-- 이행 결함을 일부러 만든다. 대상 스키마에서 계좌 하나의 잔액을 1,000원 늘리고 거래 한 건을 지운다. sysdba로 실행한다.
alter session set container = ORCLPDB1;
update bank_new.account set balance = balance + 1000 where account_no = '110-000777';
delete from bank_new.txn where txn_id = 12345;
commit;
