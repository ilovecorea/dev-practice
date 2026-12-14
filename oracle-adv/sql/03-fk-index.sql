-- 거래 테이블의 외래 키 열(account_no)에 인덱스를 만든다.
create index txn_account_ix on txn (account_no);
