-- 정기적금 계좌의 회차 납입과 해지 내역 대조
SET LINESIZE 150
SET PAGESIZE 100
COLUMN account_no FORMAT A12
COLUMN status FORMAT A6
SELECT a.account_no,
       a.status,
       i.rounds,
       i.late_rounds,
       i.early_rounds,
       i.paid_sum,
       (SELECT NVL(SUM(h.amount), 0) FROM txn_history h
         WHERE h.account_no = a.account_no AND h.txn_type = '10') AS deposit_sum,
       (SELECT NVL(SUM(h.amount), 0) FROM txn_history h
         WHERE h.account_no = a.account_no AND h.txn_type = '31') AS interest,
       (SELECT NVL(SUM(h.amount), 0) FROM txn_history h
         WHERE h.account_no = a.account_no AND h.txn_type = '20') AS paid_out,
       a.balance
  FROM account a
  JOIN (SELECT account_no,
               COUNT(*) AS rounds,
               SUM(CASE WHEN paid_date > due_date THEN 1 ELSE 0 END) AS late_rounds,
               SUM(CASE WHEN paid_date < due_date THEN 1 ELSE 0 END) AS early_rounds,
               SUM(amount) AS paid_sum
          FROM installment_payment
         GROUP BY account_no) i ON i.account_no = a.account_no
 ORDER BY a.account_no;
