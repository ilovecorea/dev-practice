set linesize 200 pagesize 100
col name for a36
col value for a12
show sga
select name, round(bytes/1024/1024) mb, resizeable from v$sgainfo order by bytes desc;
select name, value from v$parameter
 where name in ('sga_target','sga_max_size','pga_aggregate_target','pga_aggregate_limit','memory_target','processes','db_block_size','cpu_count')
 order by name;
