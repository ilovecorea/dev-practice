-- 고객 1번의 계좌와 2026년 3월 거래를 조인하는 SQL의 예상 실행 계획을 본다.
set linesize 200 pagesize 100 feedback off
explain plan for
select a.account_no, a.product_code, t.txn_id, t.txn_at, t.amount
  from account a join txn t on t.account_no = a.account_no
 where a.customer_id = 1
   and t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00';
select * from table(dbms_xplan.display());
