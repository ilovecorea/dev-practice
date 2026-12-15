-- 2027-02-25, 2027-03-25 급여 이체 파일과 잔액 확정 기준 행. DEPOSIT 사용자로 실행한다.
INSERT INTO deposit_bulk_credit (biz_date, line_no, account_no, amount, ref_no)
VALUES (DATE '2027-02-25', 1, 'D000000003', 2000000, 'SAL20270225-0001');
INSERT INTO deposit_bulk_credit (biz_date, line_no, account_no, amount, ref_no)
VALUES (DATE '2027-03-25', 1, 'D000000003', 2000000, 'SAL20270325-0001');

-- 마감을 처음 실행하기 전 영업일의 기준 행. 이 번호까지의 거래는 앞 편들에서 만든 거래다.
INSERT INTO deposit_close (biz_date, last_tx_id)
SELECT DATE '2027-02-24', MAX(tx_id) FROM deposit_tx;
COMMIT;

SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, last_tx_id FROM deposit_close;
