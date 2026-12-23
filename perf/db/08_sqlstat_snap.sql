-- 7편: 부하 테스트 전에 PERF 사용자가 실행한 SQL의 누적 통계를 저장해 둔다. PERF로 접속해 실행한다.
-- 테스트가 끝나면 08_sqlstat_diff.sql로 그사이 늘어난 값을 SQL별로 본다.
-- 실행 계획이 바뀌면 같은 SQL에 새 커서(child)가 생기고 이전 커서는 사라질 수 있으므로, 커서 단위로 저장한다.
-- 인덱스를 바꾸면 커서가 무효화되고 같은 자리에 다시 적재되어 누적값이 0부터 다시 쌓이므로, 적재 횟수(LOADS)도 저장한다.
BEGIN
  EXECUTE IMMEDIATE 'DROP TABLE sqlstat_snap PURGE';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
CREATE TABLE sqlstat_snap AS
SELECT sql_id, child_address, loads, executions execs, elapsed_time ela_us, cpu_time cpu_us,
       buffer_gets gets, disk_reads reads, rows_processed rws, parse_calls parses
FROM v$sql WHERE parsing_schema_name = 'PERF';
