-- 마감한 영업일의 집계를 거래 내역으로 다시 계산해 대조한다(정상이면 첫 조회와 둘째 조회에 행이 없다)
SET LINESIZE 150
SET PAGESIZE 100
COLUMN reason FORMAT A60

SELECT c.biz_date, c.txn_count, h.cnt, c.credit_amt, h.credit, c.debit_amt, h.debit
  FROM daily_close c
  LEFT JOIN (SELECT biz_date, COUNT(*) AS cnt,
                    NVL(SUM(CASE WHEN txn_type IN ('10', '21', '30', '31') THEN amount END), 0) AS credit,
                    NVL(SUM(CASE WHEN txn_type IN ('11', '20', '40') THEN amount END), 0) AS debit
               FROM txn_history
              GROUP BY biz_date) h ON h.biz_date = c.biz_date
 WHERE NVL(h.cnt, 0) <> c.txn_count OR NVL(h.credit, 0) <> c.credit_amt OR NVL(h.debit, 0) <> c.debit_amt;

-- 계좌 잔액이 마지막 거래의 거래 후 잔액과 다른 계좌(그날 거래가 없는 계좌도 찾는다)
SELECT a.account_no, a.balance, h.balance_after
  FROM account a
  JOIN (SELECT account_no, balance_after,
               ROW_NUMBER() OVER (PARTITION BY account_no ORDER BY txn_seq DESC) AS rn
          FROM txn_history) h ON h.account_no = a.account_no AND h.rn = 1
 WHERE a.balance <> h.balance_after
 ORDER BY a.account_no;

-- 마감 결과와 예외로 등록한 계좌
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, txn_count, credit_amt, debit_amt, exception_cnt
  FROM daily_close ORDER BY biz_date;
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, account_no, reason
  FROM close_exception ORDER BY biz_date, account_no;
