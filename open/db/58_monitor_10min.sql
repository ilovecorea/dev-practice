-- 지정한 시간대를 10분 단위로 나눠 거래 코드별 시스템 오류 건수를 출력한다. TOBE로 접속해 실행한다.
DEFINE hh = '14'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN slot     FORMAT A6 HEADING '구간'
COLUMN inquiry  FORMAT 9,999 HEADING '조회'
COLUMN deposit  FORMAT 9,999 HEADING '입금'
COLUMN withdraw FORMAT 9,999 HEADING '출금'
COLUMN sys_err  FORMAT 9,999 HEADING '시스템오류'
SELECT TO_CHAR(requested_at, 'HH24') || ':' || LPAD(FLOOR(TO_NUMBER(TO_CHAR(requested_at, 'MI')) / 10) * 10, 2, '0') slot,
       COUNT(CASE WHEN trx_code = 'INQUIRY' THEN 1 END) inquiry,
       COUNT(CASE WHEN trx_code = 'DEPOSIT' THEN 1 END) deposit,
       COUNT(CASE WHEN trx_code = 'WITHDRAW' THEN 1 END) withdraw,
       COUNT(CASE WHEN result_code LIKE 'E9%' THEN 1 END) sys_err
  FROM online_trx_log
 WHERE TO_CHAR(requested_at, 'HH24') = '&hh'
 GROUP BY TO_CHAR(requested_at, 'HH24') || ':' || LPAD(FLOOR(TO_NUMBER(TO_CHAR(requested_at, 'MI')) / 10) * 10, 2, '0')
 ORDER BY 1;
SELECT trx_code, result_code, COUNT(*) cnt, TO_CHAR(MIN(requested_at), 'HH24:MI:SS') first_at,
       TO_CHAR(MAX(requested_at), 'HH24:MI:SS') last_at
  FROM online_trx_log WHERE result_code LIKE 'E9%'
 GROUP BY trx_code, result_code;
