-- 이자 결산 내역의 적수를 하루씩 다시 계산해 저장된 적수와 대조한다
SET LINESIZE 120
COLUMN account_no FORMAT A12
WITH cal AS (
  SELECT DATE '2026-01-01' + LEVEL - 1 AS d
    FROM dual
 CONNECT BY LEVEL <= 731
), daily AS (
  SELECT s.account_no, s.base_date, c.d,
         (SELECT MAX(h.balance_after) KEEP (DENSE_RANK LAST ORDER BY h.txn_seq)
            FROM txn_history h
           WHERE h.account_no = s.account_no
             AND h.biz_date <= c.d) AS bal
    FROM interest_settle s
    JOIN cal c ON c.d >= s.from_date AND c.d < s.to_date
)
SELECT d.account_no,
       TO_CHAR(d.base_date, 'YYYY-MM-DD') AS base_date,
       COUNT(*) AS days,
       SUM(NVL(d.bal, 0)) AS daily_sum,
       MAX(s.jeoksu) AS saved_jeoksu
  FROM daily d
  JOIN interest_settle s ON s.account_no = d.account_no AND s.base_date = d.base_date
 GROUP BY d.account_no, d.base_date
 ORDER BY d.account_no, d.base_date;
