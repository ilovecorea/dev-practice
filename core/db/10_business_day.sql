-- 영업일 달력, 시스템 통제 값, 채널별 거래 시간. CORE로 접속해 실행한다.
CREATE TABLE biz_calendar (
    cal_date     DATE         PRIMARY KEY,
    holiday_yn   CHAR(1)      NOT NULL CHECK (holiday_yn IN ('Y', 'N')),
    holiday_name VARCHAR2(50)
);

-- 2026-12-01 ~ 2027-01-31: 토요일과 일요일은 휴일, 나머지는 영업일로 넣는다.
INSERT INTO biz_calendar (cal_date, holiday_yn, holiday_name)
SELECT d,
       CASE WHEN TO_CHAR(d, 'DY', 'NLS_DATE_LANGUAGE=AMERICAN') IN ('SAT', 'SUN') THEN 'Y' ELSE 'N' END,
       CASE TO_CHAR(d, 'DY', 'NLS_DATE_LANGUAGE=AMERICAN') WHEN 'SAT' THEN '토요일' WHEN 'SUN' THEN '일요일' END
FROM (SELECT DATE '2026-12-01' + LEVEL - 1 AS d FROM dual CONNECT BY LEVEL <= 62);

-- 공휴일은 따로 표시한다.
UPDATE biz_calendar SET holiday_yn = 'Y', holiday_name = '성탄절' WHERE cal_date = DATE '2026-12-25';
UPDATE biz_calendar SET holiday_yn = 'Y', holiday_name = '1월 1일' WHERE cal_date = DATE '2027-01-01';

CREATE TABLE sys_control (
    ctl_key    VARCHAR2(20) PRIMARY KEY,
    ctl_value  VARCHAR2(50) NOT NULL,
    updated_at DATE DEFAULT SYSDATE NOT NULL
);
INSERT INTO sys_control (ctl_key, ctl_value) VALUES ('BIZ_DATE', '20261215');

CREATE TABLE channel_time_rule (
    channel      VARCHAR2(10) PRIMARY KEY,
    open_hm      CHAR(4)      NOT NULL,
    close_hm     CHAR(4)      NOT NULL,
    holiday_open CHAR(1)      NOT NULL CHECK (holiday_open IN ('Y', 'N'))
);
INSERT INTO channel_time_rule VALUES ('BRANCH',   '0900', '1600', 'N');
INSERT INTO channel_time_rule VALUES ('ATM',      '0700', '2330', 'Y');
INSERT INTO channel_time_rule VALUES ('INTERNET', '0000', '2400', 'Y');
INSERT INTO channel_time_rule VALUES ('OPER',     '0000', '2400', 'Y');

-- 거래 내역과 거래 로그에 영업일을 남긴다.
ALTER TABLE tx_history ADD (biz_date CHAR(8));
ALTER TABLE tx_log ADD (biz_date CHAR(8));
COMMIT;
