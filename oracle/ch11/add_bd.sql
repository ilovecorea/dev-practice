SELECT cal_date AS third_business_day
  FROM (SELECT cal_date, ROW_NUMBER() OVER (ORDER BY cal_date) AS rn
          FROM business_calendar
         WHERE cal_date > DATE '2026-12-23'
           AND business_yn = 'Y')
 WHERE rn = 3;
SELECT TO_CHAR(cal_date, 'YYYY-MM') AS ym,
       COUNT(*) AS days,
       COUNT(CASE business_yn WHEN 'Y' THEN 1 END) AS business_days
  FROM business_calendar
 GROUP BY TO_CHAR(cal_date, 'YYYY-MM')
 ORDER BY ym;
