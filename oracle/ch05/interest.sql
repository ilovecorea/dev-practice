SELECT account_no, balance, interest_rate,
       balance * interest_rate / 100 * 30 / 365 AS raw_interest,
       ROUND(balance * interest_rate / 100 * 30 / 365) AS round_interest,
       TRUNC(balance * interest_rate / 100 * 30 / 365) AS trunc_interest,
       TRUNC(balance * interest_rate / 100 * 30 / 365, -1) AS trunc10_interest
  FROM account WHERE status = 'ACTIVE' ORDER BY account_no;
