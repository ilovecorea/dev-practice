-- TOBE 스키마의 테이블과 제약 조건을 확인한다. TOBE로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN table_name FORMAT A20
COLUMN pk FORMAT 99
COLUMN fk FORMAT 99
COLUMN uk FORMAT 99
COLUMN ck FORMAT 99
SELECT t.table_name,
       COUNT(CASE WHEN c.constraint_type = 'P' THEN 1 END) pk,
       COUNT(CASE WHEN c.constraint_type = 'R' THEN 1 END) fk,
       COUNT(CASE WHEN c.constraint_type = 'U' THEN 1 END) uk,
       COUNT(CASE WHEN c.constraint_type = 'C' AND c.search_condition_vc NOT LIKE '%IS NOT NULL' THEN 1 END) ck
  FROM user_tables t
  LEFT JOIN user_constraints c ON c.table_name = t.table_name
 GROUP BY t.table_name
 ORDER BY t.table_name;

COLUMN tbl FORMAT A20
SELECT 'CUSTOMER' tbl, COUNT(*) rows_cnt FROM customer
UNION ALL SELECT 'ACCOUNT', COUNT(*) FROM account
UNION ALL SELECT 'ACCOUNT_TRANSACTION', COUNT(*) FROM account_transaction;
