-- 통계를 다시 수집하면서 이 테이블을 쓰는 커서를 바로 무효화한다.
exec dbms_stats.gather_table_stats(user, 'TXN_CH', no_invalidate => false)
