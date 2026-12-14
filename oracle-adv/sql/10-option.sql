-- 이 데이터베이스에 Partitioning 기능이 설치되어 있는지 본다.
col parameter format a20
col value format a10
select parameter, value from v$option where parameter = 'Partitioning';
