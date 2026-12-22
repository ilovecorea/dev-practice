-- 다른 세션을 막고 있는 세션의 SID와 SERIAL#, 그리고 강제로 끊는 명령을 출력한다.
set linesize 200
col username for a8
col kill_command for a60
alter session set container = ORCLPDB1;
select s.sid, s.serial#, s.username, s.status,
       'alter system kill session ''' || s.sid || ',' || s.serial# || ''' immediate;' kill_command
  from v$session s
 where s.sid in (select blocking_session from v$session where blocking_session is not null);
