SELECT t.txn_id, t.account_no, t.txn_type, t.amount,
       TO_CHAR(t.txn_at, 'YYYY-MM-DD HH24:MI') AS txn_at,
       TO_CHAR(c.cal_date, 'DY') AS dy,
       (SELECT MIN(n.cal_date) FROM business_calendar n
         WHERE n.cal_date > c.cal_date AND n.business_yn = 'Y') AS next_business_day
  FROM txn t
  JOIN business_calendar c ON c.cal_date = TRUNC(t.txn_at)
 WHERE c.business_yn = 'N'
 ORDER BY t.txn_at;
