-- 원본과 대상에서 값이 다른 행을 찾아, 어느 쪽에만 있는 행인지 함께 출력한다. sysdba로 실행한다.
alter session set container = FREEPDB1;
set linesize 200
col side format a8
col account_no format a12
col txn_type format a8
select 'BANK' side, account_no, balance from (select account_no, balance from bank.account minus select account_no, balance from bank_new.account)
union all
select 'BANK_NEW', account_no, balance from (select account_no, balance from bank_new.account minus select account_no, balance from bank.account)
order by account_no, side;

select 'BANK' side, txn_id, account_no, txn_type, amount
  from (select txn_id, account_no, txn_type, amount from bank.txn
        minus select txn_id, account_no, txn_type, amount from bank_new.txn)
union all
select 'BANK_NEW', txn_id, account_no, txn_type, amount
  from (select txn_id, account_no, txn_type, amount from bank_new.txn
        minus select txn_id, account_no, txn_type, amount from bank.txn)
order by txn_id, side;
