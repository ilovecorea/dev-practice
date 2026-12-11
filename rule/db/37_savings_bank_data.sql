-- 지급준비자산 비율, 2026년 11월 수신 잔액, 분기말 대차대조표, 보고 기한 규칙
-- 금융 업무 규정 실습 9편 "비율과 잔액, 보고 규칙 넣기" 절에서 쓴다. 36번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
SET ECHO OFF FEEDBACK ON

INSERT INTO sb_reserve_rate VALUES ('INSTALLMENT', 0.10, '감독규정 제24조제1항제1호: 수입부금(급부구부금 제외)과 적금 총액의 100분의 10 이상');
INSERT INTO sb_reserve_rate VALUES ('DEPOSIT', 0.05, '감독규정 제24조제1항제2호: 수입예금 총액에서 분기말 자기자본을 뺀 금액의 100분의 5 이상');
INSERT INTO sb_reserve_rate VALUES ('CENTRAL_SHARE', 0.80, '감독규정 제24조제2항제2호: 중앙회 예탁금은 지급준비자산 합계액 중 100분의 80 이상');

-- 2026년 11월 1일부터 30일까지 매일의 잔액
INSERT INTO sb_daily_balance (base_date, kind, balance)
SELECT DATE '2026-10-31' + LEVEL, '부금', 200000000 FROM dual CONNECT BY LEVEL <= 30;
INSERT INTO sb_daily_balance (base_date, kind, balance)
SELECT DATE '2026-10-31' + LEVEL, '적금', 3000000000 + LEVEL * 1000000 FROM dual CONNECT BY LEVEL <= 30;
INSERT INTO sb_daily_balance (base_date, kind, balance)
SELECT DATE '2026-10-31' + LEVEL, '예금', 50000000000 + LEVEL * 10000000 FROM dual CONNECT BY LEVEL <= 30;

-- 분기말 대차대조표: 분기말, 자산총액, 부채총액. 11월의 필요 금액에는 9월 말의 자기자본을 쓴다
INSERT INTO sb_quarter_bs VALUES (DATE '2026-06-30', 59000000000, 53500000000);
INSERT INTO sb_quarter_bs VALUES (DATE '2026-09-30', 60000000000, 54000000000);

-- 감독 보고와 공시의 기한 규칙과 근거
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('MONTHLY', '업무보고서(월)', '저축은행', '월말', '다음달말일', 'N', '법 제22조의5제1항, 시행세칙 제18조');
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('RESERVE', '지급준비자산 예치', '저축은행', '월말', '다음달10일', 'N', '감독규정 제24조제3항');
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('DISC_Q', '경영공시(분기)', '저축은행', '분기말', '2개월', 'Y', '감독규정 제42조제1항 단서');
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('DISC_Y', '경영공시(결산)', '저축은행', '결산일', '3개월', 'N', '감독규정 제42조제1항');
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('CLOSING', '결산 업무보고서', '저축은행', '결산일', '1개월', 'N', '시행세칙 제36조의2제1항');
INSERT INTO sb_report_rule (report_code, report_name, submitter, base_kind, due_rule, skip_on_closing, basis) VALUES ('CENTRAL_Q', '지급준비예탁금회계 보고', '중앙회', '분기말', '다음달10일', 'N', '감독규정 제37조제4항');

-- 12월 결산을 가정한다
INSERT INTO sb_base_date VALUES (DATE '2026-09-30', '월말');
INSERT INTO sb_base_date VALUES (DATE '2026-09-30', '분기말');
INSERT INTO sb_base_date VALUES (DATE '2026-11-30', '월말');
INSERT INTO sb_base_date VALUES (DATE '2026-12-31', '월말');
INSERT INTO sb_base_date VALUES (DATE '2026-12-31', '분기말');
INSERT INTO sb_base_date VALUES (DATE '2026-12-31', '결산일');

-- 제출 목표일 계산에 쓰는 공휴일
INSERT INTO sb_holiday VALUES (DATE '2026-10-09', '한글날');
INSERT INTO sb_holiday VALUES (DATE '2026-12-25', '기독탄신일');
INSERT INTO sb_holiday VALUES (DATE '2027-01-01', '1월 1일');
COMMIT;
