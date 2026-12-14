-- 2026년 3월 거래의 금액 합계를 일반 테이블과 파티션 테이블에서 구하고, 실행 계획과 읽은 블록 수를 비교한다.
set linesize 150 pagesize 100
select /*+ gather_plan_statistics */ sum(amount) from txn
where txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
select * from table(dbms_xplan.display_cursor(format => 'ALLSTATS LAST +PARTITION -NOTE'));
select /*+ gather_plan_statistics */ sum(amount) from txn_part
where txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
select * from table(dbms_xplan.display_cursor(format => 'ALLSTATS LAST +PARTITION -NOTE'));
