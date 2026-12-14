SELECT account_no, TO_CHAR(balance, 'FM999,999,999,999,990') AS balance_txt, TO_CHAR(interest_rate, 'FM990.000') AS rate_txt
  FROM account ORDER BY account_no FETCH FIRST 3 ROWS ONLY;
SELECT TO_CHAR(999999999999999, 'FM999,999,999,999,990') AS max_amt, TO_CHAR(1234567890123, '999,999,999') AS overflow FROM dual;
