SELECT COUNT(*) AS cnt, COUNT(birth_date) AS birth_cnt,
       ROUND(AVG(MONTHS_BETWEEN(DATE '2026-12-31', birth_date) / 12), 1) AS avg_age
  FROM customer;
SELECT COUNT(*) AS cnt, COUNT(dep) AS dep_cnt, SUM(dep) AS dep_total,
       AVG(dep) AS avg_dep, ROUND(AVG(NVL(dep, 0))) AS avg_dep_zero
  FROM (SELECT CASE WHEN txn_type = 'DEPOSIT' THEN amount END AS dep
          FROM txn
         WHERE txn_at >= DATE '2026-12-01');
