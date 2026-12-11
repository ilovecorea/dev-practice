-- 9편 실습 객체를 지운다
-- 금융 업무 규정 실습 9편 "실습 테이블과 뷰 지우기" 절에서 쓴다.
-- RULEBOOK 계정으로 실행한다.
SET ECHO OFF FEEDBACK ON
DROP VIEW v_report_due;
DROP VIEW v_reserve_check;
DROP VIEW v_reserve_required;
DROP TABLE sb_holiday PURGE;
DROP TABLE sb_base_date PURGE;
DROP TABLE sb_report_rule PURGE;
DROP TABLE sb_reserve_holding PURGE;
DROP TABLE sb_reserve_rate PURGE;
DROP TABLE sb_quarter_bs PURGE;
DROP TABLE sb_daily_balance PURGE;
