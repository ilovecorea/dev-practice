-- 필요 지급준비자산, 예치 실적, 보고 기한을 조회한다
-- 금융 업무 규정 실습 9편 "지급준비자산과 보고 기한 조회하기" 절에서 쓴다. ReserveDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 200 PAGESIZE 100 FEEDBACK OFF
COLUMN base_month FORMAT A7
COLUMN report_name FORMAT A24
COLUMN submitter FORMAT A8
COLUMN base_date FORMAT A10
COLUMN due_date FORMAT A14
COLUMN target_date FORMAT A14
COLUMN avg_installment FORMAT 999,999,999,999
COLUMN avg_deposit FORMAT 999,999,999,999
COLUMN equity FORMAT 999,999,999,999
COLUMN req_installment FORMAT 999,999,999,999
COLUMN req_deposit FORMAT 999,999,999,999
COLUMN req_total FORMAT 999,999,999,999
COLUMN req_central FORMAT 999,999,999,999
COLUMN held_total FORMAT 999,999,999,999
COLUMN held_central FORMAT 999,999,999,999

-- 월평균 잔액, 자기자본, 필요 지급준비자산
SELECT TO_CHAR(base_month, 'YYYY-MM') AS base_month, days_loaded, avg_installment, avg_deposit, equity,
       req_installment, req_deposit
  FROM v_reserve_required;

-- 필요 금액과 예치 실적, 마지막 예치일과 예치 기한
SELECT TO_CHAR(base_month, 'YYYY-MM') AS base_month, req_total, req_central, held_total, held_central,
       TO_CHAR(last_deposited, 'MM-DD') AS last_dep, TO_CHAR(deposit_due, 'MM-DD') AS due
  FROM v_reserve_check;

-- 보고와 공시별 기한과 제출 목표일. 요일을 함께 보여 준다
SELECT report_name, submitter, TO_CHAR(base_date, 'YYYY-MM-DD') AS base_date,
       TO_CHAR(due_date, 'YYYY-MM-DD DY', 'NLS_DATE_LANGUAGE=KOREAN') AS due_date,
       TO_CHAR(target_date, 'YYYY-MM-DD DY', 'NLS_DATE_LANGUAGE=KOREAN') AS target_date
  FROM v_report_due
 ORDER BY base_date, due_date, report_name;
