-- 기준 데이터. 이름, 전화번호, 계좌번호는 모두 실습용으로 지어낸 값이다.
-- 고객 3명
INSERT INTO customer VALUES (1, '김민수', DATE '1985-03-14', '010-2345-6789', '101');
INSERT INTO customer VALUES (2, '이서연', DATE '1992-11-02', '010-9876-5432', '101');
INSERT INTO customer VALUES (3, '박지훈', DATE '1978-07-21', '010-5555-1234', '205');
-- 계좌 4개. 고객 1은 입출금 예금과 정기예금을 함께 갖는다.
INSERT INTO account VALUES ('101-01-000017', 1, 'DDA', DATE '2019-04-01', 1520000);
INSERT INTO account VALUES ('101-02-000025', 1, 'TDA', DATE '2025-06-10', 30000000);
INSERT INTO account VALUES ('101-01-000033', 2, 'DDA', DATE '2021-01-15', 84000);
INSERT INTO account VALUES ('205-01-000041', 3, 'DDA', DATE '2016-09-30', 2750000);
