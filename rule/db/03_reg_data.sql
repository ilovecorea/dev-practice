-- 금융 업무 규정 실습 1편 "데이터 넣고 조회하기" 절에서 쓴다. 02번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 규정 문서 8건, 고액현금거래 보고 기준금액의 변경 이력, 업무 규칙 5건을 넣는다.
-- 2026년 12월 9일 국가법령정보센터 기준
-- 규정 문서: 문서 ID, 이름, 단계, 소관, 상위 문서, 공포 번호, 시행일. 상위 문서를 먼저 넣는다
INSERT INTO reg_doc VALUES ('FTRA',     '특정 금융거래정보의 보고 및 이용 등에 관한 법률', '법률', '금융위원회', NULL, '법률 제21857호', DATE '2026-10-02');
INSERT INTO reg_doc VALUES ('FTRA_DEC', '특정 금융거래정보의 보고 및 이용 등에 관한 법률 시행령', '대통령령', '금융위원회', 'FTRA', '대통령령 제36902호', DATE '2026-12-03');
INSERT INTO reg_doc VALUES ('RN',       '금융실명거래 및 비밀보장에 관한 법률', '법률', '금융위원회', NULL, '법률 제20894호', DATE '2025-04-01');
INSERT INTO reg_doc VALUES ('MSB',      '상호저축은행법', '법률', '금융위원회', NULL, '법률 제21446호', DATE '2026-07-01');
INSERT INTO reg_doc VALUES ('MSB_DEC',  '상호저축은행법 시행령', '대통령령', '금융위원회', 'MSB', '대통령령 제36804호', DATE '2026-11-10');
INSERT INTO reg_doc VALUES ('MSB_RULE', '상호저축은행법 시행규칙', '총리령', '금융위원회', 'MSB_DEC', '총리령 제1937호', DATE '2024-01-19');
INSERT INTO reg_doc VALUES ('MSB_SUP',  '상호저축은행업감독규정', '고시', '금융위원회', 'MSB_RULE', '금융위원회고시 제2026-40호', DATE '2026-10-02');
INSERT INTO reg_doc VALUES ('MSB_DET',  '상호저축은행업감독업무시행세칙', '세칙', '금융감독원', 'MSB_SUP', '금융감독원세칙', DATE '2025-11-05');

-- 고액현금거래 보고 기준금액. 적용 기간이 겹치지 않게 넣고, 마지막 행은 종료일을 비워 둔다
INSERT INTO reg_param VALUES ('CTR_THRESHOLD', 'FTRA_DEC', '부칙(대통령령 제19054호) 제2항', 50000000, DATE '2006-01-18', DATE '2007-12-31');
INSERT INTO reg_param VALUES ('CTR_THRESHOLD', 'FTRA_DEC', '부칙(대통령령 제19054호) 제2항', 30000000, DATE '2008-01-01', DATE '2009-12-31');
INSERT INTO reg_param VALUES ('CTR_THRESHOLD', 'FTRA_DEC', '제8조의2제1항', 20000000, DATE '2010-01-01', DATE '2019-06-30');
INSERT INTO reg_param VALUES ('CTR_THRESHOLD', 'FTRA_DEC', '제8조의2제1항', 10000000, DATE '2019-07-01', NULL);

-- 업무 규칙과 근거 조문
INSERT INTO reg_rule VALUES ('R-RN-01',  '거래자의 실명으로 금융거래', 'RN', '제3조제1항');
INSERT INTO reg_rule VALUES ('R-CTR-01', '고액현금거래 보고 대상 판정', 'FTRA', '제4조의2제1항');
INSERT INTO reg_rule VALUES ('R-CTR-02', '고액현금거래 기준금액 합산', 'FTRA_DEC', '제8조의2제2항');
INSERT INTO reg_rule VALUES ('R-CTR-03', '분할거래 의심 보고', 'FTRA', '제4조의2제2항');
INSERT INTO reg_rule VALUES ('R-TERMS-01', '약관 제정·개정 후 금융위원회 보고', 'MSB', '제18조의3제1항');

COMMIT;
