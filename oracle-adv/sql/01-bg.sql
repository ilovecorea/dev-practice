set linesize 200 pagesize 100
col name for a6
col description for a50
select name, description from v$bgprocess
 where paddr <> '00' and name in ('PMON','PMAN','LREG','SMON','DBW0','LGWR','CKPT','MMON','MMNL','RECO','ARC0')
 order by name;
