-- 고객 이름: 고객 번호로 만든 대체 이름. 원래 이름은 남기지 않는다.
UPDATE customer SET name = '고객' || LPAD(cust_id, 6, '0');
-- 생년월일: 연도만 남기고 1월 1일로 바꾼다. 나이 기준 업무 규칙은 연도로 시험한다.
UPDATE customer SET birth_date = TRUNC(birth_date, 'YYYY');
-- 전화번호: 가운데 네 자리와 끝 네 자리를 고객 번호로 만든 값으로 바꾼다.
UPDATE customer SET phone = '010-' || LPAD(MOD(cust_id, 10000), 4, '0') || '-' || LPAD(MOD(cust_id * 7919, 10000), 4, '0');
-- 계좌번호: 지점, 과목 자리는 그대로 두고 일련번호를 비밀 키로 만든 해시값으로 바꾼다.
-- 같은 원래 번호는 언제나 같은 번호로 바뀌므로, 거래 내역 테이블의 계좌번호와 연결이 유지된다.
UPDATE account SET account_no = SUBSTR(account_no, 1, 7)
    || LPAD(MOD(TO_NUMBER(SUBSTR(STANDARD_HASH(:mask_key || account_no, 'SHA256'), 1, 12), 'XXXXXXXXXXXX'), 1000000), 6, '0');
