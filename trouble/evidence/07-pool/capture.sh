#!/bin/sh
# 7편 실측: 대외 기관 응답을 10초로 늦추고 타행 이체 30건을 동시에 보낸다. trouble-practice 폴더에서 실행.
# 사용법: capture.sh <폴더 이름> [API 경로] [compose 덮어쓰기 파일]
E=$PWD/evidence/07-pool/$1; rm -rf $E; mkdir -p $E
API=${2:-/api/interbank-transfers}
if [ -n "$3" ]; then docker compose -f compose.yaml -f "$3" up -d --force-recreate app >/dev/null 2>&1
else docker compose up -d --force-recreate app >/dev/null 2>&1; fi
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
curl -s 'localhost:9090/delay?ms=50' >/dev/null
curl -s -X POST "localhost:8090$API?from=110-100&amount=1" >/dev/null
curl -s 'localhost:9090/delay?ms=10000' > $E/delay.txt
date +%T > $E/t0.txt
for i in $(seq 1 30); do
  curl -s -m 90 -o $E/transfer-$i.body -w "$i %{http_code} %{time_total}\n" -X POST \
    "localhost:8090$API?from=110-$i&amount=1" > $E/transfer-$i.code 2>&1 &
done
sleep 3
date +%T > $E/t3.txt
curl -s -m 90 -o $E/balance.body -w "balance %{http_code} %{time_total}\n" localhost:8090/api/accounts/110-99 > $E/balance.code 2>&1 &
curl -s -m 90 -o $E/health.body -w "health %{http_code} %{time_total}\n" localhost:8090/actuator/health > $E/health.code 2>&1 &
curl -s -m 90 -o $E/product.body -w "product %{http_code} %{time_total}\n" localhost:8090/api/products/1 > $E/product.code 2>&1 &
sleep 2
docker exec trouble-app jcmd 1 Thread.print > $E/dump1.txt
docker exec trouble-app sh -c 'ss -tn state established "( sport = :8080 )" | wc -l' > $E/conns.txt 2>&1
sleep 20
docker exec trouble-app jcmd 1 Thread.print > $E/dump2.txt
wait
date +%T > $E/t-end.txt
curl -s 'localhost:9090/delay?ms=50' >/dev/null
cp logs/app.log $E/app.log 2>/dev/null
cat $E/*.code | sort -n > $E/results.txt
echo done
