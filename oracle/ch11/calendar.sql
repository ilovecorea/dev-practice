BEGIN
  EXECUTE IMMEDIATE 'DROP TABLE business_calendar PURGE';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP TABLE holiday PURGE';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
CREATE TABLE holiday (
  holiday_date  DATE CONSTRAINT holiday_pk PRIMARY KEY,
  holiday_name  VARCHAR2(30 CHAR) NOT NULL
);
INSERT INTO holiday (holiday_date, holiday_name)
SELECT DATE '2026-12-25', '기독탄신일' FROM dual
UNION ALL
SELECT DATE '2027-01-01', '1월 1일' FROM dual;
CREATE TABLE business_calendar AS
SELECT d.cal_date,
       d.cal_date - TRUNC(d.cal_date, 'IW') + 1 AS day_no,
       CASE WHEN d.cal_date - TRUNC(d.cal_date, 'IW') + 1 IN (6, 7) OR h.holiday_date IS NOT NULL
            THEN 'N' ELSE 'Y' END AS business_yn,
       h.holiday_name
  FROM (SELECT DATE '2026-12-01' + LEVEL - 1 AS cal_date
          FROM dual
        CONNECT BY LEVEL <= DATE '2027-02-01' - DATE '2026-12-01') d
  LEFT JOIN holiday h ON h.holiday_date = d.cal_date;
ALTER TABLE business_calendar ADD CONSTRAINT business_calendar_pk PRIMARY KEY (cal_date);
SELECT COUNT(*) AS days, MIN(cal_date) AS first_day, MAX(cal_date) AS last_day,
       SUM(CASE business_yn WHEN 'Y' THEN 1 ELSE 0 END) AS business_days
  FROM business_calendar;
SELECT cal_date, TO_CHAR(cal_date, 'DY') AS dy, day_no, business_yn, holiday_name
  FROM business_calendar
 WHERE cal_date BETWEEN DATE '2026-12-23' AND DATE '2027-01-04'
 ORDER BY cal_date;
