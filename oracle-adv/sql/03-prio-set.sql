-- 26ai 전용. 우선순위가 높은 트랜잭션이 5초 넘게 기다리면, 막고 있는 낮은 우선순위 트랜잭션을 롤백하게 한다.
alter session set container = ORCLPDB1;
alter system set priority_txns_high_wait_target = 5;
