-- 보호 한도와 상품, 실습 고객의 계좌와 대출
-- 금융 업무 규정 실습 8편 "한도와 상품, 계좌 넣기" 절에서 쓴다. 32번으로 테이블을 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
INSERT INTO protect_limit VALUES ('일반', 100000000, '예금자보호법 제32조제2항, 시행령 제18조제7항제1호라목');
INSERT INTO protect_limit VALUES ('연금저축', 100000000, '예금자보호법 시행령 제18조제7항제1호나목');
INSERT INTO protect_limit VALUES ('퇴직연금', 100000000, '예금자보호법 시행령 제18조제7항제1호가목(가입자별)');

INSERT INTO protect_product VALUES ('SAVING', '보통예금', 'Y', '일반', '예금자보호법 제2조제2호가목');
INSERT INTO protect_product VALUES ('TERM', '정기예금', 'Y', '일반', '예금자보호법 제2조제2호가목');
INSERT INTO protect_product VALUES ('PENSION', '연금저축예금', 'Y', '연금저축', '예금자보호법 시행령 제18조제7항제1호나목');
INSERT INTO protect_product VALUES ('DC', '확정기여형 퇴직연금 예금', 'Y', '퇴직연금', '예금자보호법 시행령 제3조제1항제3호가목, 제18조제7항제1호가목');
INSERT INTO protect_product VALUES ('CD', '양도성예금증서', 'N', NULL, '예금자보호법 시행령 제3조제2항제2호');

-- 계좌: 계좌번호, 고객, 상품, 원금, 이자, 마지막 거래일, 만기일, 상태.
-- Q401과 Q402의 계좌는 보호 금액 계산에, Q403의 계좌는 휴면예금 실습에 쓴다.
-- Q403의 000006과 000007은 2026년 12월 9일 기준으로 소멸시효가 완성되었고, 000008은 완성되지 않았다
INSERT INTO prot_account VALUES ('120-004-000001', 'Q401', 'SAVING', 30000000, 0, DATE '2026-12-01', NULL, '정상');
INSERT INTO prot_account VALUES ('120-004-000002', 'Q401', 'TERM', 80000000, 1200000, DATE '2025-12-10', DATE '2026-12-10', '정상');
INSERT INTO prot_account VALUES ('120-004-000003', 'Q401', 'PENSION', 50000000, 0, DATE '2026-11-25', NULL, '정상');
INSERT INTO prot_account VALUES ('120-004-000004', 'Q402', 'TERM', 60000000, 600000, DATE '2026-03-02', DATE '2027-03-02', '정상');
INSERT INTO prot_account VALUES ('120-004-000005', 'Q402', 'CD', 50000000, 0, DATE '2026-09-01', DATE '2027-03-01', '정상');
INSERT INTO prot_account VALUES ('120-004-000006', 'Q403', 'SAVING', 250000, 0, DATE '2021-06-30', NULL, '정상');
INSERT INTO prot_account VALUES ('120-004-000007', 'Q403', 'TERM', 5000000, 0, DATE '2020-03-15', DATE '2021-03-15', '정상');
INSERT INTO prot_account VALUES ('120-004-000008', 'Q403', 'SAVING', 800000, 0, DATE '2022-01-10', NULL, '정상');

-- Q402의 대출. 일반 구분의 예금 합계에서 뺀다
INSERT INTO prot_loan VALUES ('L-2026-0101', 'Q402', 20000000);
COMMIT;
