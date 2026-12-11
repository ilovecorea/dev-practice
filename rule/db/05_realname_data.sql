-- 금융 업무 규정 실습 2편 "규칙 데이터 넣기" 절에서 쓴다. 04번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 실지명의와 실명확인 증표의 허용 조합, 근거 문서, 실명확인을 생략하는 송금의 한도를 넣는다.
-- 2026년 12월 9일 국가법령정보센터 기준
-- 고객 구분별 실지명의의 종류: 고객 구분, 실명번호 종류, 근거 조문
INSERT INTO rn_name_rule VALUES ('개인',     '주민등록번호',     '시행령 제3조제1호');
INSERT INTO rn_name_rule VALUES ('재외국민', '여권번호',         '시행령 제3조제1호 단서');
INSERT INTO rn_name_rule VALUES ('재외국민', '재외국민등록번호', '시행령 제3조제1호 단서');
INSERT INTO rn_name_rule VALUES ('법인',     '사업자등록번호',   '시행령 제3조제2호');
INSERT INTO rn_name_rule VALUES ('법인',     '납세번호',         '시행령 제3조제2호 단서');
INSERT INTO rn_name_rule VALUES ('단체',     '고유번호',         '시행령 제3조제3호 단서');
INSERT INTO rn_name_rule VALUES ('단체',     '납세번호',         '시행령 제3조제3호 단서');
INSERT INTO rn_name_rule VALUES ('외국인',   '외국인등록번호',   '시행령 제3조제4호');
INSERT INTO rn_name_rule VALUES ('외국인',   '여권번호',         '시행령 제3조제4호 단서');
INSERT INTO rn_name_rule VALUES ('외국인',   '신분증번호',       '시행령 제3조제4호 단서');

-- 실명확인 증표: 고객 구분, 실명번호 종류, 증표, 근거 조문
INSERT INTO rn_doc_rule VALUES ('개인', '주민등록번호', '주민등록증',              '시행령 제4조의2제1항제1호가목');
INSERT INTO rn_doc_rule VALUES ('개인', '주민등록번호', '모바일 주민등록증',       '시행령 제4조의2제1항제1호가목');
INSERT INTO rn_doc_rule VALUES ('개인', '주민등록번호', '국가기관 등 발급 증표',   '시행령 제4조의2제1항제1호가목 단서');
INSERT INTO rn_doc_rule VALUES ('개인', '주민등록번호', '주민등록표 초본과 신분증', '시행령 제4조의2제1항제1호가목 단서');
INSERT INTO rn_doc_rule VALUES ('개인', '주민등록번호', '주민등록표 초본과 법정대리인 증표', '시행령 제4조의2제1항제1호나목');
INSERT INTO rn_doc_rule VALUES ('재외국민', '여권번호',         '여권',           '시행령 제4조의2제1항제1호다목');
INSERT INTO rn_doc_rule VALUES ('재외국민', '재외국민등록번호', '재외국민등록증', '시행령 제4조의2제1항제1호다목');
INSERT INTO rn_doc_rule VALUES ('법인', '사업자등록번호', '사업자등록증',          '시행령 제4조의2제1항제2호');
INSERT INTO rn_doc_rule VALUES ('법인', '납세번호',       '납세번호 부여 문서',    '시행령 제4조의2제1항제2호');
INSERT INTO rn_doc_rule VALUES ('단체', '고유번호',       '고유번호 부여 문서',    '시행령 제4조의2제1항제3호 단서');
INSERT INTO rn_doc_rule VALUES ('단체', '납세번호',       '납세번호 부여 문서',    '시행령 제4조의2제1항제3호 단서');
INSERT INTO rn_doc_rule VALUES ('외국인', '외국인등록번호', '외국인등록증',        '시행령 제4조의2제1항제4호');
INSERT INTO rn_doc_rule VALUES ('외국인', '여권번호',       '여권',                '시행령 제4조의2제1항제4호');
INSERT INTO rn_doc_rule VALUES ('외국인', '신분증번호',     '신분증',              '시행령 제4조의2제1항제4호');

-- 1편의 규정 근거 테이블에 시행령 문서, 송금 한도(RN_REMIT_EXEMPT_LIMIT), 업무 규칙을 더한다
INSERT INTO reg_doc VALUES ('RN_DEC', '금융실명거래 및 비밀보장에 관한 법률 시행령', '대통령령', '금융위원회', 'RN', '대통령령 제36925호', DATE '2026-12-08');
INSERT INTO reg_param VALUES ('RN_REMIT_EXEMPT_LIMIT', 'RN_DEC', '제4조제1항제3호', 1000000, DATE '1997-12-31', NULL);
INSERT INTO reg_rule VALUES ('R-RN-02', '실명확인 생략 거래 판정', 'RN_DEC', '제4조제1항');
INSERT INTO reg_rule VALUES ('R-RN-03', '실명확인 증표 확인',     'RN_DEC', '제4조의2제1항');
INSERT INTO reg_rule VALUES ('R-RN-04', '차명거래 금지 설명',     'RN',     '제3조제6항');

COMMIT;
