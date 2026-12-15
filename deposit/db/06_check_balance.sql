-- 계좌 잔액과 거래 내역의 합계가 다른 계좌를 찾는다(취소 거래와 결산이자 포함)
SET LINESIZE 120
COLUMN account_no FORMAT A12
SELECT a.account_no,
       a.balance,
       NVL(SUM(CASE WHEN h.txn_type IN ('10', '21', '30') THEN h.amount
                    WHEN h.txn_type IN ('20', '11') THEN -h.amount END), 0) AS history_sum
  FROM account a
  LEFT JOIN txn_history h ON h.account_no = a.account_no
 WHERE a.product_code = '101'
 GROUP BY a.account_no, a.balance
HAVING a.balance <> NVL(SUM(CASE WHEN h.txn_type IN ('10', '21', '30') THEN h.amount
                                 WHEN h.txn_type IN ('20', '11') THEN -h.amount END), 0)
 ORDER BY a.account_no;
