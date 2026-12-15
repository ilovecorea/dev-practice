-- 정기예금 계좌의 약정이율, 해지 내역, 잔액 대조
SET LINESIZE 140
COLUMN account_no FORMAT A12
COLUMN status FORMAT A6
SELECT a.account_no,
       a.status,
       TO_CHAR(a.open_date, 'YYYY-MM-DD') AS open_date,
       TO_CHAR(a.close_date, 'YYYY-MM-DD') AS close_date,
       a.contract_rate,
       SUM(CASE WHEN h.txn_type = '10' THEN h.amount ELSE 0 END) AS principal,
       SUM(CASE WHEN h.txn_type = '31' THEN h.amount ELSE 0 END) AS interest,
       SUM(CASE WHEN h.txn_type = '20' THEN h.amount ELSE 0 END) AS paid,
       a.balance
  FROM account a
  JOIN product p ON p.product_code = a.product_code
  LEFT JOIN txn_history h ON h.account_no = a.account_no
 WHERE p.deposit_type = 'T'
   AND a.contract_rate IS NOT NULL
 GROUP BY a.account_no, a.status, a.open_date, a.close_date, a.contract_rate, a.balance
 ORDER BY a.account_no;
