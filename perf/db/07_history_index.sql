-- 5편: 병목 가설을 확인하려고 거래 내역 조회 조건에 맞는 인덱스를 만든다. PERF로 접속해 실행한다.
-- 인덱스 설계와 실행 계획은 7편에서 다룬다. 원래 상태로 되돌리려면 아래 DROP INDEX를 실행한다.
CREATE INDEX transfer_log_from_ix ON transfer_log (from_account, transfer_id);
-- DROP INDEX transfer_log_from_ix;
