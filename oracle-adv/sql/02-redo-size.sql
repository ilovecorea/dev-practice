-- 같은 계좌 100개를 바꾸는 UPDATE 한 번이 만드는 리두와 언두의 양을 확인한다.
set linesize 200 pagesize 100 feedback off
col name for a24
variable r number
begin
  select s.value into :r from v$mystat s join v$statname n on n.statistic# = s.statistic# where n.name = 'redo size';
end;
/
update account set balance = balance + 1000 where account_no <= '110-000100';
-- 지금 트랜잭션이 쓰고 있는 언두 블록 수와 언두 레코드 수
select t.used_ublk undo_blocks, t.used_urec undo_records
  from v$transaction t join v$session s on s.taddr = t.addr
 where s.sid = sys_context('userenv', 'sid');
select s.value - :r redo_bytes from v$mystat s join v$statname n on n.statistic# = s.statistic# where n.name = 'redo size';
rollback;
