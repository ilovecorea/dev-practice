-- 정제한 뒤 이행한 결과를 확인한다. TOBE로 접속해 실행한다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN item FORMAT A40
SELECT '고객 수' item, COUNT(*) val FROM customer
UNION ALL SELECT '계좌 수', COUNT(*) FROM account
UNION ALL SELECT '거래 내역 수', COUNT(*) FROM account_transaction
UNION ALL SELECT '이름 끝에 공백이 있는 고객', COUNT(*) FROM customer WHERE customer_name <> RTRIM(customer_name)
UNION ALL SELECT '생년월일이 빈 개인 고객', COUNT(*) FROM customer WHERE birth_date IS NULL AND customer_type = 'PERSON'
UNION ALL SELECT '이행에서 제외한 계좌', COUNT(*) FROM cleanse_list WHERE run_tag = 'RUN2' AND action = 'EXCL'
UNION ALL SELECT '이행에서 제외한 계좌의 거래 내역 수', COUNT(*) FROM asis.trx_hist
           WHERE acct_no IN (SELECT key_value FROM cleanse_list WHERE run_tag = 'RUN2' AND action = 'EXCL')
UNION ALL SELECT '이행에서 제외한 계좌의 잔액 합계', SUM(TO_NUMBER(before_value)) FROM cleanse_list WHERE run_tag = 'RUN2' AND action = 'EXCL'
UNION ALL SELECT '업무 확인을 요청한 계좌', COUNT(*) FROM cleanse_list WHERE run_tag = 'RUN2' AND action = 'CHECK';
