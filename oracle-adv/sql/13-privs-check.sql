-- 대상 스키마 계정으로 접속해, 원본 계정이 SYS에게 받았던 동적 성능 뷰 조회 권한(7편 07-grant.sql)이 없을 때 어떤 오류가 발생하는지 본다.
select count(*) from v$sql_workarea;
