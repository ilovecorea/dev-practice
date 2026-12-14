SELECT *
  FROM (SELECT TRUNC(cal_date, 'IW') AS week_start,
               day_no,
               TO_CHAR(cal_date, 'DD') || CASE business_yn WHEN 'N' THEN '*' END AS day_label
          FROM business_calendar
         WHERE cal_date BETWEEN DATE '2026-12-01' AND DATE '2026-12-31')
 PIVOT (MAX(day_label) FOR day_no IN (1 AS 월, 2 AS 화, 3 AS 수, 4 AS 목, 5 AS 금, 6 AS 토, 7 AS 일))
 ORDER BY week_start;
