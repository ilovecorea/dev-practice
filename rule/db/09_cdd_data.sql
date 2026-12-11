-- 금융 업무 규정 실습 3편 "기준 데이터 넣기" 절에서 쓴다. 08번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 위험 요소, 위험등급별 확인 항목, 재확인 주기, 근거 문서, 일회성 금융거래를 넣는다.
-- 고객확인 위험 요소. 국가 요소는 고객의 국적이다. basis가 '내부 기준'인 행은 금융회사가 업무지침으로 정하는 값이다.
INSERT INTO cdd_factor VALUES ('국가',     'KR',      '대한민국',                         '보통', '내부 기준');
INSERT INTO cdd_factor VALUES ('국가',     'XX',      '실습용 일반 국가',                 '보통', '내부 기준');
INSERT INTO cdd_factor VALUES ('국가',     'ZZ',      '실습용 고위험 국가',               '높음', '업무규정 제29조제2항제1호');
INSERT INTO cdd_factor VALUES ('고객유형', 'GOV',     '국가기관, 지방자치단체',           '낮음', '업무규정 제30조제2항제1호');
INSERT INTO cdd_factor VALUES ('고객유형', 'LISTED',  '공시의무가 있는 상장회사',         '낮음', '업무규정 제30조제2항제3호');
INSERT INTO cdd_factor VALUES ('고객유형', 'IND',     '국내 거주 개인',                   '보통', '내부 기준');
INSERT INTO cdd_factor VALUES ('고객유형', 'PEP',     '외국의 정치적 주요인물',           '높음', '업무규정 제30조제3항제2호');
INSERT INTO cdd_factor VALUES ('고객유형', 'NONRES',  '비거주자',                         '높음', '업무규정 제30조제3항제3호');
INSERT INTO cdd_factor VALUES ('상품',     'DEMAND',  '보통예금',                         '보통', '내부 기준');
INSERT INTO cdd_factor VALUES ('상품',     'CD_BEARER', '양도성 예금증서(증서식 무기명)', '높음', '업무규정 제31조제3항제1호');

-- 위험등급별 확인 항목. 높음 등급은 신원정보에 추가정보를 더해 확인한다.
-- 신원정보 네 항목(성명, 실명번호, 주소, 연락처)은 세 등급에 모두 넣는다
INSERT INTO cdd_item_rule SELECT g.grade, i.code, i.name, i.basis
  FROM (SELECT '높음' grade FROM dual UNION ALL SELECT '보통' FROM dual UNION ALL SELECT '낮음' FROM dual) g,
       (SELECT 'NAME' code, '성명' name, '업무규정 제38조제1항제1호' basis FROM dual
        UNION ALL SELECT 'RN',   '실명번호', '업무규정 제38조제1항제3호' FROM dual
        UNION ALL SELECT 'ADDR', '주소',     '업무규정 제38조제1항제5호' FROM dual
        UNION ALL SELECT 'TEL',  '연락처',   '업무규정 제38조제1항제5호' FROM dual) i;
INSERT INTO cdd_item_rule VALUES ('높음', 'JOB',     '직업 또는 업종',   '업무규정 제42조제2항제1호');
INSERT INTO cdd_item_rule VALUES ('높음', 'PURPOSE', '거래의 목적',      '업무규정 제42조제2항제2호');
INSERT INTO cdd_item_rule VALUES ('높음', 'FUNDS',   '거래자금의 원천',  '업무규정 제42조제2항제3호');

-- 위험등급별 재확인 주기(개월). 법령에는 위험도에 따라 정한다는 내용만 있으므로 실습에서 정한 값이다.
INSERT INTO cdd_policy VALUES ('REVIEW_MONTHS_높음', 12, '내부 기준(시행령 제10조의6제2항)');
INSERT INTO cdd_policy VALUES ('REVIEW_MONTHS_보통', 36, '내부 기준(시행령 제10조의6제2항)');
INSERT INTO cdd_policy VALUES ('REVIEW_MONTHS_낮음', 36, '내부 기준(시행령 제10조의6제2항)');

-- 근거 문서와 일회성 금융거래 기준금액
INSERT INTO reg_doc VALUES ('AML_REG', '자금세탁방지 및 공중협박자금조달금지에 관한 업무규정', '고시', '금융정보분석원', 'FTRA_DEC', '금융정보분석원고시 제2025-2호', DATE '2026-01-22');
INSERT INTO reg_param VALUES ('CDD_ONETIME_KRW', 'FTRA_DEC', '제10조의3제1항제3호나목', 15000000, DATE '2019-07-01', DATE '2021-03-24');
INSERT INTO reg_param VALUES ('CDD_ONETIME_KRW', 'FTRA_DEC', '제10조의3제1항제3호나목', 10000000, DATE '2021-03-25', NULL);
INSERT INTO reg_rule VALUES ('R-CDD-01', '계좌 신규 개설 시 고객확인', 'FTRA', '제5조의2제1항제1호');
INSERT INTO reg_rule VALUES ('R-CDD-02', '고위험 고객의 추가정보 확인', 'FTRA', '제5조의2제1항제2호');
INSERT INTO reg_rule VALUES ('R-CDD-03', '고객확인 불가 시 거래 거절', 'FTRA', '제5조의2제4항제1호');
INSERT INTO reg_rule VALUES ('R-CDD-04', '일회성 금융거래 7일 합산(연결거래)', 'AML_REG', '제23조제2항');

-- 일회성 금융거래(자기앞수표 발행). party_key는 실명번호 해시 대신 쓰는 실습용 값이다.
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P001', DATE '2026-12-01', '자기앞수표 발행', 4000000);
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P001', DATE '2026-12-04', '자기앞수표 발행', 3000000);
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P001', DATE '2026-12-07', '자기앞수표 발행', 3500000);
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P002', DATE '2026-12-01', '자기앞수표 발행', 6000000);
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P002', DATE '2026-12-09', '자기앞수표 발행', 5000000);
INSERT INTO onetime_tx (party_key, tx_date, tx_kind, amount) VALUES ('P003', DATE '2026-12-08', '자기앞수표 발행', 10000000);
COMMIT;
