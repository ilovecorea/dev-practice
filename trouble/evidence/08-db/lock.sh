#!/bin/sh
# 8편 실측: SQL*Plus 세션이 110-1 행을 잠근 채 40초 동안 커밋하지 않는 동안 출금 요청을 보낸다.
# 사용법: lock.sh <폴더 이름> [출금 API 경로]
E=$PWD/evidence/08-db/${1:-lock}; API=${2:-/api/db/withdraw}; rm -rf $E; mkdir -p $E
(printf "UPDATE account SET balance = balance - 1000 WHERE account_no = '110-1';\n"; sleep 40; printf "ROLLBACK;\nEXIT\n") \
  | docker exec -i trouble-oracle sqlplus -s bank/bank@FREEPDB1 > $E/blocker.txt 2>&1 &
sleep 2
date +%T > $E/t0.txt
for i in $(seq 1 8); do
  curl -s -m 90 -o $E/w-$i.body -w "withdraw-110-1 $i %{http_code} %{time_total}\n" -X POST \
    "localhost:8090$API?from=110-1&amount=1" > $E/w-$i.code 2>&1 &
done
sleep 1
curl -s -m 90 -o $E/other.body -w "withdraw-110-2 %{http_code} %{time_total}\n" -X POST "localhost:8090/api/db/withdraw?from=110-2&amount=1" > $E/other.code 2>&1 &
curl -s -m 90 -o $E/balance.body -w "balance %{http_code} %{time_total}\n" localhost:8090/api/accounts/110-5 > $E/balance.code 2>&1 &
sleep 4
docker exec trouble-app jcmd 1 Thread.print > $E/dump.txt
docker exec -i trouble-oracle sqlplus -s system/oracle@FREEPDB1 < db/sessions.sql > $E/sessions.txt 2>&1
for m in hikaricp.connections.active hikaricp.connections.pending; do
  echo "$m $(curl -s localhost:8090/actuator/metrics/$m | python3 -c 'import sys,json;print(json.load(sys.stdin)["measurements"][0]["value"])')"
done > $E/metrics.txt
wait
cp logs/app.log $E/app.log
cat $E/*.code | sort > $E/results.txt
echo done
