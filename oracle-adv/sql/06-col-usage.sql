-- 옵티마이저가 기록한 거래 채널 테이블의 열 사용 정보를 본다.
set linesize 200 pagesize 100 long 100000 longchunksize 100000 feedback off
select dbms_stats.report_col_usage(user, 'TXN_CH') from dual;
