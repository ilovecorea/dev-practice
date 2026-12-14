-- 세션 B: 세션 A가 COMMIT 하기 전에 같은 계좌를 읽고, 언두를 적용한 횟수를 본다.
set linesize 200 feedback off
variable u number
begin
  select s.value into :u from v$mystat s join v$statname n on n.statistic# = s.statistic#
   where n.name = 'data blocks consistent reads - undo records applied';
end;
/
select balance from account where account_no = '110-000001';
select s.value - :u undo_records_applied from v$mystat s join v$statname n on n.statistic# = s.statistic#
 where n.name = 'data blocks consistent reads - undo records applied';
