-- 거래 테이블에 (계좌 번호, 거래 시각) 결합 인덱스를 만든다(4편, 5편과 같다).
create index txn_acct_at_ix on txn (account_no, txn_at);
