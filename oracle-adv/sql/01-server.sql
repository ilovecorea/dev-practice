-- 이 세션을 처리하는 서버 프로세스의 운영체제 프로세스 번호(spid)를 확인한다.
set linesize 200
col program for a40
select p.spid, p.program, round(p.pga_alloc_mem/1024/1024, 1) pga_mb
  from v$process p join v$session s on s.paddr = p.addr
 where s.sid = sys_context('userenv', 'sid');
exec dbms_session.sleep(8)
