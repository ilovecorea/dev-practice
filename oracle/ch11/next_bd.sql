SELECT b.base_date,
       (SELECT MIN(c.cal_date)
          FROM business_calendar c
         WHERE c.cal_date > b.base_date
           AND c.business_yn = 'Y') AS next_business_day
  FROM (SELECT DATE '2026-12-22' AS base_date FROM dual UNION ALL
        SELECT DATE '2026-12-24' FROM dual UNION ALL
        SELECT DATE '2026-12-31' FROM dual) b
 ORDER BY b.base_date;
