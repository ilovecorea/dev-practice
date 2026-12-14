-- 오류 스택(ORA-06512)에 나온 줄 번호로 패키지 본문의 소스를 찾는다.
set linesize 150 pagesize 100
col text format a90
select line, text from user_source
where name = 'ACCT_PKG' and type = 'PACKAGE BODY' and line in (9, 17, 23, 24)
order by line;
