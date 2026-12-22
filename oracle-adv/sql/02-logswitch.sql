-- 로그 스위치를 발생시키고, 리두 로그 그룹의 상태와 아카이브 로그 파일을 확인한다.
set linesize 200 pagesize 100
col name for a70
select group#, sequence#, status, archived from v$log order by group#;
alter system switch logfile;
alter system checkpoint;
-- ARCn이 아카이브 로그 파일을 다 쓸 때까지 3초 기다린다.
exec dbms_session.sleep(3)
select group#, sequence#, status, archived from v$log order by group#;
select sequence#, name, round(blocks*block_size/1024/1024) mb from v$archived_log
 where sequence# >= (select max(sequence#) - 1 from v$archived_log) order by sequence#;
