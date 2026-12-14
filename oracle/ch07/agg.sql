SELECT COUNT(*) AS cnt, COUNT(memo) AS memo_cnt, COUNT(DISTINCT account_no) AS acct_cnt,
       SUM(amount) AS total, MIN(amount) AS min_amt, MAX(amount) AS max_amt
  FROM txn;
SELECT COUNT(*) AS cnt, SUM(amount) AS total, NVL(SUM(amount), 0) AS total_nvl
  FROM txn
 WHERE txn_at >= DATE '2027-01-01';
