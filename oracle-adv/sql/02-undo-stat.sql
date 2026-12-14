-- 언두 사용 통계: 가장 길었던 조회 시간(초), ORA-01555 발생 횟수, 만료 전 언두를 덮어쓴 횟수
set linesize 200
alter session set container = FREEPDB1;
select max(maxquerylen) max_query_sec, sum(ssolderrcnt) ora_01555, sum(unxpstealcnt) unexpired_steal
  from v$undostat;
