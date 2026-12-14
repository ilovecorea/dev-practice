#!/bin/sh
# 6편 실측: 정규식 요청 2건을 보내고 시간별로 기록한다. trouble-practice 폴더에서 실행.
E=evidence/06-cpu/run2; rm -rf $E; mkdir -p $E
docker compose restart app >/dev/null 2>&1
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
date +%T > $E/t-start.txt
for i in 1 2; do
  curl -s -m 10 -o /dev/null -w "%{http_code} %{time_total}\n" --data-binary @bulk/broken.csv \
    -H 'Content-Type: text/plain' localhost:8090/api/bulk-transfers/validate > $E/curl$i.code 2>&1 &
done
sleep 4
date +%T > $E/t-stats.txt
docker stats --no-stream trouble-app > $E/docker-stats.txt
docker exec trouble-app top -b -H -n 1 -w 512 -p 1 > $E/top1.txt
docker exec trouble-app jcmd 1 Thread.print > $E/dump1.txt
sleep 5
docker exec trouble-app jcmd 1 Thread.print > $E/dump2.txt
docker exec -i trouble-app sh -s 1 3 < cpu-threads.sh > $E/cpu-threads.txt
wait
date +%T > $E/t-after-timeout.txt
docker exec trouble-app top -b -H -n 1 -w 512 -p 1 > $E/top2.txt
sleep 30
date +%T > $E/t-end.txt
docker exec trouble-app top -b -H -n 1 -w 512 -p 1 > $E/top3.txt
docker logs --since 2m trouble-app > $E/docker-logs.txt 2>&1
echo done
