-- 금융 업무 규정 실습 4편 "기준 데이터와 거래 넣기" 절에서 쓴다. 1편의 03번과 4편의 12번을 실행한 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 합산 제외 사유, 내부 기준, 근거 문서, 거래자 여섯 명의 현금 거래를 넣는다.
-- 합산에서 제외하는 금액의 종류
INSERT INTO ctr_exclude_rule VALUES ('REMIT_1M', '100만원 이하의 원화 송금(무통장입금 포함)', '시행령 제8조의2제4항제1호');
INSERT INTO ctr_exclude_rule VALUES ('FX_1M',    '100만원 이하에 상당하는 외국통화의 매입, 매각', '시행령 제8조의2제4항제2호');
INSERT INTO ctr_exclude_rule VALUES ('UTILITY',  '공과금 등 수납', '감독규정 제9조제1호');
INSERT INTO ctr_exclude_rule VALUES ('COURT',    '법원공탁금, 정부와 법원 보관금, 송달료 지출', '감독규정 제9조제2호');
INSERT INTO ctr_exclude_rule VALUES ('GIRO',     '은행지로장표에 의한 수납', '감독규정 제9조제3호');
INSERT INTO ctr_exclude_rule VALUES ('PREPAID',  '100만원 이하의 선불카드 거래', '감독규정 제9조제4호');

-- 분할거래 검토 기준(비율, 기간, 일수)은 법령에 고려 요소만 있으므로 실습에서 정한 값이다.
-- CTR_DUE_DAYS만 법률에서 온 값이다.
INSERT INTO aml_policy VALUES ('SPLIT_LOWER_PCT', 80, '내부 기준(감독규정 제4조제1항)');
INSERT INTO aml_policy VALUES ('SPLIT_DAYS',       7, '내부 기준(감독규정 제4조제1항)');
INSERT INTO aml_policy VALUES ('SPLIT_COUNT',      3, '내부 기준(감독규정 제4조제1항)');
INSERT INTO aml_policy VALUES ('CTR_DUE_DAYS',    30, '특정금융정보법 제4조의2제1항');

-- 합산 제외 사유의 근거인 감독규정 문서를 1편의 reg_doc에 더한다
INSERT INTO reg_doc VALUES ('FTR_SUP', '특정 금융거래정보 보고 및 감독규정', '고시', '금융정보분석원', 'FTRA_DEC', '금융정보분석원고시 제2026-3호', DATE '2026-10-02');
-- R-CTR-01~03은 1편에서 넣었다. 합산 제외 규칙만 더한다.
INSERT INTO reg_rule VALUES ('R-CTR-04', '고액현금거래 합산 제외 금액', 'FTRA_DEC', '제8조의2제4항');

-- 현금 거래. party_key는 실지명의(실명번호 해시) 대신 쓰는 실습용 값이다.
-- P001: 두 지점에서 나눠 영수, 합계 1,100만원
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P001', 'B01', DATE '2026-12-08', '영수', 7000000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P001', 'B02', DATE '2026-12-08', '영수', 4000000);
-- P002: 같은 날 600만원 영수, 600만원 지급. 지급과 영수를 따로 합산한다
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P002', 'B01', DATE '2026-12-08', '영수', 6000000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P002', 'B01', DATE '2026-12-08', '지급', 6000000);
-- P003: 950만원 영수와 공과금 200만원 수납
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P003', 'B01', DATE '2026-12-08', '영수', 9500000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount, exclude_code) VALUES ('P003', 'B01', DATE '2026-12-08', '영수', 2000000, 'UTILITY');
-- P004: 980만원에서 990만원씩 세 지점에서 사흘 동안 영수
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P004', 'B01', DATE '2026-12-07', '영수', 9900000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P004', 'B02', DATE '2026-12-08', '영수', 9800000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P004', 'B03', DATE '2026-12-09', '영수', 9900000);
-- P005: 정확히 1,000만원 지급
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P005', 'B02', DATE '2026-12-08', '지급', 10000000);
-- P006: 950만원 영수와 80만원 무통장입금 송금
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount) VALUES ('P006', 'B03', DATE '2026-12-08', '영수', 9500000);
INSERT INTO cash_tx (party_key, branch_code, tx_date, direction, amount, exclude_code) VALUES ('P006', 'B03', DATE '2026-12-08', '영수', 800000, 'REMIT_1M');
COMMIT;
