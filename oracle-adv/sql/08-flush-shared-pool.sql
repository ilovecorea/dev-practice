-- 앞 편에서 실행한 SQL이 V$SQL 결과에 섞이지 않게 공유 풀을 비운다(SYS로 실행, 실습 환경에서만).
alter system flush shared_pool;
