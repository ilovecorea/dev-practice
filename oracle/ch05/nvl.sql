SELECT txn_id, memo,
       NVL(memo, '(메모 없음)') AS nvl_memo,
       NVL2(memo, '있음', '없음') AS has_memo,
       COALESCE(memo, txn_type, '-') AS coal
  FROM txn WHERE txn_id IN (8, 10, 17);
SELECT 10 + NULL AS plus_null, NVL(NULL, 0) + 10 AS nvl_plus FROM dual;
SELECT account_no, status, NVL(TO_CHAR(closed_on, 'YYYY-MM-DD'), '해지 전') AS closed
  FROM account WHERE customer_id = 3;
