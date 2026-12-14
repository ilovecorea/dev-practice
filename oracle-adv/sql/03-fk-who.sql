-- 외래 키 실습에서 세션 B를 막고 있는 세션과, 두 세션의 TX 잠금과 TM 잠금을 테이블 이름과 함께 본다.
alter session set container = FREEPDB1;
set linesize 200 pagesize 100
col event for a30
col object_name for a10
select sid, blocking_session blocker, event from v$session
 where username = 'BANK' and type = 'USER' order by sid;
col type for a4
select l.sid, l.type, l.id1, l.id2, l.lmode, l.request, l.block, o.object_name
  from v$lock l join v$session s on s.sid = l.sid
  left join dba_objects o on l.type = 'TM' and o.object_id = l.id1
 where s.username = 'BANK' and l.type in ('TX', 'TM')
 order by l.sid, l.type, o.object_name;
