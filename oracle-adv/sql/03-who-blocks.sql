-- 잠금을 기다리는 세션과, 그 세션을 막고 있는 세션을 찾는다.
alter session set container = ORCLPDB1;
set linesize 200 pagesize 100
col username for a8
col event for a32
col sql_text for a60
select s.sid, s.username, s.blocking_session blocker, s.event, s.seconds_in_wait wait_sec, q.sql_text
  from v$session s left join v$sql q on q.sql_id = s.sql_id and q.child_number = s.sql_child_number
 where s.username = 'BANK' and s.type = 'USER'
 order by s.sid;
col type for a4
select l.sid, l.type, l.id1, l.id2, l.lmode, l.request, l.block
  from v$lock l join v$session s on s.sid = l.sid
 where s.username = 'BANK' and l.type in ('TX', 'TM')
 order by l.sid, l.type;
