-- 열 순서를 바꾼 (거래 시각, 계좌 번호) 인덱스를 만든다.
create index txn_at_acct_ix on txn (txn_at, account_no);
