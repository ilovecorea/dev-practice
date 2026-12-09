-- 고객 이름: 고객 번호로 만든 대체 이름. 원래 이름은 남기지 않는다.
UPDATE customer SET name = '고객' || LPAD(cust_id, 6, '0');
-- 생년월일: 연도만 남기고 1월 1일로 바꾼다. 나이 기준 업무 규칙은 연도로 시험한다.
UPDATE customer SET birth_date = TRUNC(birth_date, 'YYYY');
-- 전화번호: 가운데 네 자리와 끝 네 자리를 고객 번호로 만든 값으로 바꾼다.
UPDATE customer SET phone = '010-' || LPAD(MOD(cust_id, 10000), 4, '0') || '-' || LPAD(MOD(cust_id * 7919, 10000), 4, '0');
-- 계좌번호 대응표: 지점과 과목 자리는 그대로 두고, 비밀 키로 만든 해시값 순서대로 일련번호를 새로 매긴다.
-- 같은 지점과 과목 안에서 일련번호가 하나씩 매겨지므로 새 번호는 겹치지 않는다.
-- 새 일련번호는 운영에서 쓰지 않는 900001번부터 매겨, 다른 계좌의 원래 번호와 같아지지 않게 한다.
CREATE TABLE account_map (old_no VARCHAR2(14) PRIMARY KEY, new_no VARCHAR2(14) NOT NULL UNIQUE);
INSERT INTO account_map (old_no, new_no)
SELECT account_no,
       SUBSTR(account_no, 1, 7) || TO_CHAR(900000 + ROW_NUMBER() OVER (
           PARTITION BY SUBSTR(account_no, 1, 7)
           ORDER BY STANDARD_HASH(:mask_key || account_no, 'SHA256')), 'FM000000')
  FROM account;
-- 대응표로 계좌번호를 바꾼다. 거래 내역 같은 다른 테이블도 같은 대응표로 바꾼다.
UPDATE account a SET account_no = (SELECT m.new_no FROM account_map m WHERE m.old_no = a.account_no);
