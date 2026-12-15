#!/bin/bash
# 주 센터 DB의 복제 방식을 바꾼다. 사용법: ./sync.sh on  (동기 복제) | ./sync.sh off  (비동기 복제)
[ "$1" = on ] && names=dr || names=
docker exec dr-main psql -U postgres -Atc "ALTER SYSTEM SET synchronous_standby_names = '$names'" -c "select pg_reload_conf()" >/dev/null
sleep 1
docker exec dr-main psql -U postgres -c "select application_name, state, sync_state from pg_stat_replication"
