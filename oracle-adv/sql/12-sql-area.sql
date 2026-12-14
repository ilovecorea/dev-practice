-- 12편 LiteralVsBind를 실행한 뒤, 리터럴 SQL과 바인드 변수 SQL이 공유 풀에 몇 개의 커서로 남았는지 본다.
col kind format a8
select case when sql_text like 'select /* literal */%' then 'literal' else 'bind' end kind,
       count(*) cursors, sum(executions) executions
  from v$sql
 where sql_text like 'select /* literal */%' or sql_text like 'select /* bind */%'
 group by case when sql_text like 'select /* literal */%' then 'literal' else 'bind' end
 order by 1 desc;
