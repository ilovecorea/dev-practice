-- 8편: 정기적금 실습을 되돌린다. 실습을 처음부터 다시 할 때만 실행한다.

DROP TABLE installment_payment PURGE;
DELETE FROM product_rate WHERE product_code = '301';
ALTER TABLE account DROP (monthly_amount);
COMMIT;
