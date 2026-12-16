-- 업무적 정합성, 참조 무결성, 물리 객체를 검증한다. 위반 행이 정제 기록으로 설명되면 PASS다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF FEEDBACK OFF
DELETE FROM verify_result WHERE run_tag = '&run' AND check_type IN ('RULE', 'RI', 'OBJECT');

INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH last_trx AS (
  SELECT account_no, MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY seq) last_bal
    FROM account_transaction GROUP BY account_no
),
bal_ng AS (  -- 잔액이 마지막 거래의 거래 후 잔액과 다른 계좌
  SELECT a.account_no FROM account a JOIN last_trx t ON t.account_no = a.account_no
   WHERE a.balance <> t.last_bal
),
seq_ng AS (  -- 거래 후 잔액이 직전 잔액에서 이어지지 않는 거래
  SELECT account_no FROM (
    SELECT account_no, balance_after, type, amount,
           LAG(balance_after) OVER (PARTITION BY account_no ORDER BY seq) prev
      FROM account_transaction)
   WHERE prev IS NOT NULL
     AND balance_after <> prev + CASE type WHEN 'WITHDRAW' THEN -amount ELSE amount END
)
SELECT '&run', 'U01', 'RULE', '잔액과 마지막 거래 후 잔액이 다른 계좌', NULL, NULL, NULL,
       COUNT(*),
       CASE WHEN COUNT(CASE WHEN NOT EXISTS (SELECT 1 FROM cleanse_list l
                   WHERE l.run_tag = '&run' AND l.rule_id = 'R05' AND l.key_value = b.account_no)
                 THEN 1 END) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM bal_ng b
UNION ALL
SELECT '&run', 'U02', 'RULE', '거래 후 잔액이 이어지지 않는 거래', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END FROM seq_ng
UNION ALL
SELECT '&run', 'U03', 'RULE', '잔액이 0원이 아닌 해지 계좌', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM account WHERE status = 'CLOSED' AND balance <> 0
UNION ALL
SELECT '&run', 'U04', 'RULE', '상태와 해지일이 맞지 않는 계좌', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM account WHERE (status = 'CLOSED' AND closed_on IS NULL) OR (status <> 'CLOSED' AND closed_on IS NOT NULL)
UNION ALL
SELECT '&run', 'U05', 'RULE', '첫 거래일보다 개설일이 늦은 계좌', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM account a
 WHERE a.opened_on > (SELECT TRUNC(MIN(t.transacted_at)) FROM account_transaction t
                       WHERE t.account_no = a.account_no)
UNION ALL
SELECT '&run', 'I01', 'RI', '거래 내역이 없는 계좌', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM account a WHERE NOT EXISTS (SELECT 1 FROM account_transaction t WHERE t.account_no = a.account_no)
UNION ALL
SELECT '&run', 'I02', 'RI', '계좌가 없는 고객', x.m, NULL, y.n, y.n - x.m,
       CASE WHEN y.n = x.m THEN 'PASS' ELSE 'FAIL' END
  FROM (SELECT COUNT(*) m FROM asis.cust_mst c
         WHERE NOT EXISTS (SELECT 1 FROM asis.acct_mst a WHERE a.cust_no = c.cust_no)) x,
       (SELECT COUNT(*) n FROM customer c
         WHERE NOT EXISTS (SELECT 1 FROM account a WHERE a.customer_id = c.customer_id)) y
UNION ALL
SELECT '&run', 'O01', 'OBJECT', '검증되지 않았거나 꺼진 제약 조건', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM user_constraints
 WHERE table_name IN ('CUSTOMER', 'ACCOUNT', 'ACCOUNT_TRANSACTION')
   AND (status <> 'ENABLED' OR validated <> 'VALIDATED')
UNION ALL
SELECT '&run', 'O02', 'OBJECT', '사용할 수 없는 인덱스', NULL, NULL, NULL, COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM user_indexes
 WHERE table_name IN ('CUSTOMER', 'ACCOUNT', 'ACCOUNT_TRANSACTION') AND status <> 'VALID';
COMMIT;

SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN check_id FORMAT A8
COLUMN item     FORMAT A40
COLUMN diff     FORMAT 999,999
COLUMN result   FORMAT A6
SELECT check_id, item, diff, result
  FROM verify_result WHERE run_tag = '&run' AND check_type IN ('RULE', 'RI', 'OBJECT') ORDER BY check_id;
