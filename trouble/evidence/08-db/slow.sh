#!/bin/sh
# 8편 실측: 일자별 거래 합계 API를 20건 동시에 부른다. 인자는 폴더 이름과 API 경로.
E=$PWD/evidence/08-db/${1:-slow}; API=${2:-/api/db/daily-total}; rm -rf $E; mkdir -p $E
# 앱 세션이 캐시해 둔 커서를 닫으려고 앱을 다시 시작한 뒤 공유 풀을 비운다.
docker restart trouble-app >/dev/null
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
docker exec -i trouble-oracle sqlplus -s system/oracle@ORCLPDB1 <<'S' >/dev/null
ALTER SYSTEM FLUSH SHARED_POOL;
EXIT
S
date +%T > $E/t0.txt
for i in $(seq 1 20); do
  d=$(printf "202603%02d" $i)
  curl -s -m 90 -o $E/d-$i.body -w "daily $i %{http_code} %{time_total}\n" "localhost:8090$API?date=$d" > $E/d-$i.code 2>&1 &
done
sleep 1
curl -s -m 90 -o $E/w.body -w "withdraw-110-2 %{http_code} %{time_total}\n" -X POST "localhost:8090/api/db/withdraw?from=110-2&amount=1" > $E/w.code 2>&1 &
docker stats --no-stream --format '{{.Name}} {{.CPUPerc}}' trouble-oracle trouble-app > $E/stats.txt &
sleep 2
docker exec trouble-app jcmd 1 Thread.print > $E/dump.txt
docker exec -i trouble-oracle sqlplus -s system/oracle@ORCLPDB1 < db/sessions.sql > $E/sessions.txt 2>&1
wait
docker exec -i trouble-oracle sqlplus -s system/oracle@ORCLPDB1 < db/topsql.sql > $E/topsql.txt 2>&1
cat $E/*.code | sort -k2 -n > $E/results.txt
echo done
