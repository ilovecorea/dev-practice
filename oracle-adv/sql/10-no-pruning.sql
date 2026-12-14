-- 파티션 키 열을 함수로 감싸 조건을 쓰면 파티션 프루닝이 되는지 본다.
set linesize 150 pagesize 100
select /*+ gather_plan_statistics */ sum(amount) from txn_part
where to_char(txn_at, 'YYYYMM') = '202603';
select * from table(dbms_xplan.display_cursor(format => 'ALLSTATS LAST +PARTITION -NOTE'));
