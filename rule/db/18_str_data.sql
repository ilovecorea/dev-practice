-- 금융 업무 규정 실습 5편 "탐지 규칙과 거래 넣기" 절에서 쓴다. 17번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 탐지 규칙 3건, 업무 규칙, 거래자 세 명(P101, P102, P103)의 계좌 거래를 넣는다.
-- 의심거래 탐지 규칙. 업무규정 제77조에는 주의할 거래 유형만 있으므로, 수치(param1, param2)는 실습에서 정한 값이다.
-- STR-R01: 입금 1천만원(param2) 이상이고 같은 날 입금액의 90%(param1) 이상을 출금
INSERT INTO str_rule VALUES ('STR-R01', '입금 당일 대부분 출금', '업무규정 제77조제1항제3호', 90, 10000000, 'Y');
-- STR-R02: 7일(param2) 동안의 출금 합계가 평균 잔액의 10배(param1) 이상
INSERT INTO str_rule VALUES ('STR-R02', '잔액에 비해 출금 회전이 지나치게 큼', '업무규정 제77조제1항제2호', 10, 7, 'Y');
-- STR-R03: 4편 aml_policy의 분할거래 검토 기준을 쓴다
INSERT INTO str_rule VALUES ('STR-R03', '고액현금거래 회피 분할 의심', '법 제4조의2제2항, 감독규정 제4조제1항', NULL, NULL, 'Y');

-- 업무 규칙과 근거 조문. AML_REG 문서는 3편의 09번에서 넣었다
INSERT INTO reg_rule VALUES ('R-STR-01', '의심되는 거래 보고(지체 없이, 합당한 근거 명시)', 'FTRA', '제4조제1항, 제3항');
INSERT INTO reg_rule VALUES ('R-STR-02', '보고 사실 누설 금지', 'FTRA', '제4조제6항');
INSERT INTO reg_rule VALUES ('R-STR-03', '보고 여부 검토자와 작성자 분리', 'AML_REG', '제82조제2항');

-- P101: 12월 9일 3천만원 입금 후 같은 날 2천9백만원 출금
INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after) VALUES ('110-001-000101', 'P101', DATE '2026-12-09', '입금', 30000000, 30500000);
INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after) VALUES ('110-001-000101', 'P101', DATE '2026-12-09', '출금', 29000000, 1500000);
-- P102: 12월 9일 1천2백만원 입금, 3백만원 출금
INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after) VALUES ('110-001-000102', 'P102', DATE '2026-12-09', '입금', 12000000, 20000000);
INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after) VALUES ('110-001-000102', 'P102', DATE '2026-12-09', '출금', 3000000, 17000000);
-- P103: 잔액 1백만원 계좌에 12월 3일부터 9일까지 매일 5백만원 입금 후 5백만원 출금
BEGIN
  FOR i IN 0 .. 6 LOOP
    INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after)
    VALUES ('110-001-000103', 'P103', DATE '2026-12-03' + i, '입금', 5000000, 6000000);
    INSERT INTO acct_tx (acct_no, party_key, tx_date, tx_type, amount, balance_after)
    VALUES ('110-001-000103', 'P103', DATE '2026-12-03' + i, '출금', 5000000, 1000000);
  END LOOP;
END;
/
COMMIT;
