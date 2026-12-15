#!/bin/bash
# 5편: PERF 사용자의 활성 세션이 지금 무엇을 하고 있는지 4초마다 기록한다.
# WAITING 상태면 대기 이벤트를, 아니면 CPU에서 실행 중(ON CPU)으로 센다.
# 사용법: scripts/waits.sh > waits.txt  (멈출 때는 Ctrl+C)
while true; do
  echo "== $(date +%T)"
  docker exec -i perf-oracle sqlplus -s / as sysdba <<'SQL'
set lines 200 pages 0 feedback off
alter session set container = FREEPDB1;
SELECT DECODE(state, 'WAITING', event, 'ON CPU') || ' ' || COUNT(*)
FROM v$session
WHERE username = 'PERF' AND status = 'ACTIVE'
GROUP BY DECODE(state, 'WAITING', event, 'ON CPU');
SQL
  sleep 4
done
