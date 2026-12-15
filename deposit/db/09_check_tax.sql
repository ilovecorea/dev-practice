-- 원천징수 내역 대조와 납부할 세금 집계
SET LINESIZE 140
SET PAGESIZE 100
COLUMN account_no FORMAT A12
COLUMN month FORMAT A7

-- 1. 세율로 다시 계산한 세금, 원천징수 거래 금액과 다른 내역(정상이면 행이 없다)
SELECT t.tax_txn_no, t.account_no, t.interest, t.income_tax, t.local_tax, h.amount
  FROM interest_tax t
  JOIN txn_history h ON h.txn_no = t.tax_txn_no
 WHERE t.income_tax <> TRUNC(t.interest * t.income_tax_rate / 100, -1)
    OR t.local_tax <> TRUNC(t.income_tax * 10 / 100, -1)
    OR h.amount <> t.income_tax + t.local_tax
    OR h.txn_type <> '40';

-- 2. 원천징수한 월별 합계. 다음 달 10일까지 납부할 금액이다
SELECT TO_CHAR(biz_date, 'YYYY-MM') AS month,
       COUNT(*) AS cnt,
       SUM(interest) AS interest,
       SUM(income_tax) AS income_tax,
       SUM(local_tax) AS local_tax
  FROM interest_tax
 GROUP BY TO_CHAR(biz_date, 'YYYY-MM')
 ORDER BY month;
