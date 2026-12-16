-- 이행한 데이터와 오류 기록을 지워 이행 전 상태로 되돌린다. CODE_MAP과 PRODUCT는 남긴다. TOBE로 접속해 실행한다.
ALTER TABLE account DISABLE CONSTRAINT fk_account_customer;
ALTER TABLE account_transaction DISABLE CONSTRAINT fk_transaction_account;
TRUNCATE TABLE account_transaction;
TRUNCATE TABLE account;
TRUNCATE TABLE customer;
TRUNCATE TABLE err$_customer;
TRUNCATE TABLE err$_account;
ALTER TABLE account ENABLE CONSTRAINT fk_account_customer;
ALTER TABLE account_transaction ENABLE CONSTRAINT fk_transaction_account;
