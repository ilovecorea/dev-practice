set linesize 200 pagesize 100
col name for a40
-- con_id = 0 은 인스턴스 전체의 값이다.
select name, round(value/1024/1024) mb from v$pgastat
 where con_id = 0
   and name in ('aggregate PGA target parameter', 'total PGA allocated', 'maximum PGA allocated');
