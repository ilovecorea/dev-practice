-- TRUNC(txn_at) 값으로 함수 기반 인덱스를 만든다.
create index txn_trunc_at_ix on txn (trunc(txn_at));
