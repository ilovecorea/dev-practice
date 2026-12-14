-- 거래 시각 하나로 된 인덱스를 만든다.
create index txn_at_ix on txn (txn_at);
