-- 메모리에 모아 둔 테이블 변경량을 데이터 딕셔너리에 바로 기록한다(SYS로 실행).
alter session set container = FREEPDB1;
exec dbms_stats.flush_database_monitoring_info
