-- 삭제 실습용 계좌를 하나 만든다. 이 계좌에는 거래가 없다.
insert into account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on)
values ('190-000001', 1, 'SAV01', 0, 0.1, 'ACTIVE', date '2026-12-01');
commit;
