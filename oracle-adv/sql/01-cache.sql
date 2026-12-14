-- 같은 조회를 두 번 실행하고, 실행마다 디스크에서 읽은 블록 수와 버퍼 캐시에서 읽은 블록 수를 비교한다.
set linesize 200 pagesize 100 feedback off
variable pr number
variable lr number
-- 지금까지 이 세션이 읽은 블록 수를 기억한다.
begin
  select max(decode(n.name, 'physical reads', s.value)), max(decode(n.name, 'session logical reads', s.value))
    into :pr, :lr
    from v$mystat s join v$statname n on n.statistic# = s.statistic#;
end;
/
select sum(amount) from txn where txn_id between 1 and 50000;
-- 앞에서 기억한 값과의 차이가 이번 조회에서 읽은 블록 수다.
select '1st' run, max(decode(n.name, 'physical reads', s.value)) - :pr physical_reads,
       max(decode(n.name, 'session logical reads', s.value)) - :lr logical_reads
  from v$mystat s join v$statname n on n.statistic# = s.statistic#;
begin
  select max(decode(n.name, 'physical reads', s.value)), max(decode(n.name, 'session logical reads', s.value))
    into :pr, :lr
    from v$mystat s join v$statname n on n.statistic# = s.statistic#;
end;
/
select sum(amount) from txn where txn_id between 1 and 50000;
select '2nd' run, max(decode(n.name, 'physical reads', s.value)) - :pr physical_reads,
       max(decode(n.name, 'session logical reads', s.value)) - :lr logical_reads
  from v$mystat s join v$statname n on n.statistic# = s.statistic#;
