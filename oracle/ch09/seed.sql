DELETE FROM txn;
DELETE FROM account;
DELETE FROM customer;
ALTER TABLE customer MODIFY customer_id GENERATED ALWAYS AS IDENTITY (START WITH 1);
ALTER TABLE txn MODIFY txn_id GENERATED ALWAYS AS IDENTITY (START WITH 1);

INSERT INTO customer (customer_name, birth_date) VALUES ('김하나', DATE '1985-03-14');
INSERT INTO customer (customer_name, birth_date) VALUES ('이두리', DATE '1992-11-02');
INSERT INTO customer (customer_name, birth_date) VALUES ('박세나', DATE '1978-07-21');
INSERT INTO customer (customer_name, birth_date) VALUES ('최다온', DATE '2001-05-30');
INSERT INTO customer (customer_name, birth_date) VALUES ('정유진', NULL);

INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000001', 1, 'SAVING', 4580000, 2.5, 'ACTIVE', DATE '2026-01-05', NULL);
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000002', 2, 'SAVING', 375000, 2.5, 'ACTIVE', DATE '2026-03-02', NULL);
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000003', 1, 'TERM', 5000000, 3.45, 'ACTIVE', DATE '2026-06-15', NULL);
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000004', 3, 'SAVING', 30000, 2.5, 'DORMANT', DATE '2024-02-10', NULL);
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000005', 3, 'TERM', 0, 3.2, 'CLOSED', DATE '2025-01-20', DATE '2026-01-20');
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000006', 4, 'CHECKING', 550010, 0.1, 'ACTIVE', DATE '2026-11-03', NULL);
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on, closed_on) VALUES ('110-01-000007', 5, 'SAVING', 135000, 2.5, 'ACTIVE', DATE '2026-12-01', NULL);

INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000004', 'DEPOSIT', 30000, 30000, TIMESTAMP '2024-02-10 10:12:00', '신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000005', 'DEPOSIT', 10000000, 10000000, TIMESTAMP '2025-01-20 14:05:00', '정기예금 신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000001', 'DEPOSIT', 500000, 500000, TIMESTAMP '2026-01-05 09:30:00', '신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000005', 'WITHDRAW', 10000000, 0, TIMESTAMP '2026-01-20 11:40:00', '만기 해지');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000002', 'DEPOSIT', 200000, 200000, TIMESTAMP '2026-03-02 13:00:00', '신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000003', 'DEPOSIT', 5000000, 5000000, TIMESTAMP '2026-06-15 15:20:00', '정기예금 신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000006', 'DEPOSIT', 1000000, 1000000, TIMESTAMP '2026-11-03 09:01:00', '신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000001', 'DEPOSIT', 2500000, 3000000, TIMESTAMP '2026-11-10 08:30:00', '급여');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000006', 'WITHDRAW', 350000, 650000, TIMESTAMP '2026-11-12 12:15:00', '카드 대금');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000002', 'DEPOSIT', 150000, 350000, TIMESTAMP '2026-11-15 10:00:00', NULL);
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000001', 'WITHDRAW', 800000, 2200000, TIMESTAMP '2026-11-20 18:45:00', '월세');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000006', 'DEPOSIT', 1200000, 1850000, TIMESTAMP '2026-11-25 09:00:00', '급여');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000002', 'WITHDRAW', 50000, 300000, TIMESTAMP '2026-11-30 23:59:59', '자동이체');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000001', 'WITHDRAW', 120000, 2080000, TIMESTAMP '2026-12-01 00:00:00', '관리비');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000007', 'DEPOSIT', 100000, 100000, TIMESTAMP '2026-12-01 10:30:00', '신규');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000006', 'WITHDRAW', 99990, 1750010, TIMESTAMP '2026-12-03 14:10:00', '쇼핑몰 결제');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000007', 'DEPOSIT', 35000, 135000, TIMESTAMP '2026-12-05 11:11:00', NULL);
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000001', 'DEPOSIT', 2500000, 4580000, TIMESTAMP '2026-12-08 08:30:00', '급여');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000002', 'DEPOSIT', 75000, 375000, TIMESTAMP '2026-12-09 09:15:00', '용돈');
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo) VALUES ('110-01-000006', 'WITHDRAW', 1200000, 550010, TIMESTAMP '2026-12-09 16:40:00', '적금 이체');

COMMIT;
SELECT (SELECT COUNT(*) FROM customer) AS customers, (SELECT COUNT(*) FROM account) AS accounts, (SELECT COUNT(*) FROM txn) AS txns FROM dual;
