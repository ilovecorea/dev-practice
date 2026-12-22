-- 자동 통계 수집 작업의 상태, 통계가 오래되었다고 판단하는 변경 비율, 작업이 실행되는 유지 관리 시간대를 본다(SYS로 실행).
alter session set container = ORCLPDB1;
set linesize 200 pagesize 100 feedback off
col client_name format a35
col stale_percent format a13
col window_name format a17
col repeat_interval format a55
col duration format a15
select client_name, status from dba_autotask_client;
select dbms_stats.get_prefs('STALE_PERCENT') as stale_percent from dual;
select window_name, repeat_interval, duration
  from dba_scheduler_windows where enabled = 'TRUE' order by window_name;
